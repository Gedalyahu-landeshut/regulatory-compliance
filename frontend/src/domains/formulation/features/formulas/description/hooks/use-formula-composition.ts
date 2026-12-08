// src/domains/formulation/features/formulas/description/hooks/use-formula-composition.ts
"use client"

import * as React from "react"
import { toast } from "sonner"
import {
  addFormulaLine,
  getFormulaComposition,
  listFormulaLineLotOptions,
  moveFormulaLine,
  removeFormulaLine,
  reorderFormulaLines,
  resolveRawMaterialSiteData,
  updateCompositionReferenceWeight,
  updateFormulaLine,
} from "../../api/formula-composition"
import { getPremixTree, searchCompositionCandidates } from "../../api/formula-premix"
// The feature's one narrowing of an `ApiError` rejection: the api layer
// suppresses the interceptor's toast so this hook is the single error surface,
// and a discarded `problemDetail.detail` would reach no user at all.
import { apiError, apiErrorMessage } from "../../lib/api-error"
import {
  estimateCost,
  groupByPhase,
  isPremixLine,
  premixLinePricePerKg,
  summariseComposition,
} from "../../lib/composition-math"
import type { CompositionSummary, CostEstimate, PhaseGroup } from "../../lib/composition-math"
import type {
  CompositionCandidate,
  FormulaComposition,
  FormulaLine,
  FormulaLineBatch,
  PremixLinePrice,
  PremixTree,
  RawMaterialSiteData,
  UpdateFormulaLinePatch,
} from "../../types"

export interface UseFormulaCompositionResult {
  lines: FormulaLine[]
  /** Lines gathered under one entry per phase label, in served order. */
  groups: PhaseGroup[]
  /** Site-resolved code / price / INCI for every raw material currently in the grid. */
  siteDataById: ReadonlyMap<string, RawMaterialSiteData>
  /**
   * The industrial site the site data and the Lot suggestions are resolved
   * against — the formula's. A linked batch held elsewhere is flagged against
   * it (AC23). `""` until the formula has loaded.
   */
  industrialSiteId: string
  referenceWeightG: number
  summary: CompositionSummary
  cost: CostEstimate
  /**
   * The ingredient tree of every pre-mix currently in the grid, keyed by pre-mix
   * id and ALREADY PRICED for this formula's industrial site (MP-691 §5.2).
   * Cached per (pre-mix, site) and re-resolved when the site changes, so the
   * same pre-mix shows that site's own figure (AC3).
   */
  premixTreeById: ReadonlyMap<string, PremixTree>
  /**
   * The price verdict of every PREMIX line, by line id. The row's Price cell and
   * the cost footer read the SAME verdict, so they cannot disagree (AC4).
   */
  premixPriceByLineId: ReadonlyMap<string, PremixLinePrice>
  /**
   * The pre-mix's OWN total, by line id — carried as entered, so the row can
   * warn when it is not 100 % (AC5). Absent while the tree is still resolving.
   */
  premixTotalByLineId: ReadonlyMap<string, number>
  /**
   * HOW OFTEN THE PRE-MIX TREES HAVE BEEN INVALIDATED — a counter that only ever
   * goes up, and the ONE signal that says "a pre-mix may have been edited
   * elsewhere, re-read it" (see `treeRefreshes` inside the hook).
   *
   * IT IS EXPOSED BECAUSE THE GRID IS NOT THE ONLY CONSUMER. The formula side
   * panel (MP-691 AC14) reads the SAME pre-mix through its own two reads, and
   * the round trip this counter exists for is the panel's own "Open full page"
   * link: without subscribing to it, the grid re-read the tree after that round
   * trip — new price, new total, cause note cleared — while the panel beside it
   * went on showing its first response. One signal, two consumers, both
   * subscribed: `CompositionTab` passes it to `FormulaSidePanel`, which makes it
   * a dependency of `useFormulaPanelFormula` and `useFormulaPanelComposition`.
   *
   * It is a DEPENDENCY, not a key: the panel re-reads in place rather than
   * remounting, so it keeps its scroll position and does not replay its entrance
   * animation every time the window is focused.
   */
  premixTreeRefreshes: number
  loading: boolean
  error: Error | null
  /** Reloads the composition and its site data. Wired to the error state's retry. */
  refetch: () => Promise<void>
  /**
   * Adopts a composition another writer already has in hand, ordered against
   * this hook's own loads and writes like any mutation of its own.
   *
   * ITS ONE CALLER IS MP-723'S PHASE RENAME (AC6), which lives in
   * `useFormulaProcedures` because the procedures are keyed on the phase id, but
   * whose answer is the composition — a rename rewrites `FormulaLine.phase` on
   * every line of the phase. The alternative, leaving the new label in the
   * procedures hook and overlaying it at render time, is what made the next line
   * write resend the PRE-rename label; the server then recreated the old phase,
   * moved the line into it and deleted the emptied renamed phase together with
   * its operating procedure. The label has one source of truth: these lines.
   */
  adoptComposition: (composition: FormulaComposition) => Promise<void>
  /** Resolves with the new line's id, or null when the write failed. */
  addLine: (afterLineId: string | null, phase: string) => Promise<string | null>
  /**
   * Resolves false when the edit was refused or failed, and true when it was
   * written. Nothing is written on a refusal, so a caller holding draft state
   * for the cell must re-seed it from the stored line when this resolves false —
   * `CompositionRow` does exactly that.
   */
  updateLine: (lineId: string, patch: UpdateFormulaLinePatch) => Promise<boolean>
  /**
   * Moves a line into `phase`, directly after `afterLineId` (first in the phase
   * when null) — the drag gesture, as ONE write.
   */
  moveLine: (lineId: string, phase: string, afterLineId: string | null) => Promise<void>
  /**
   * Resolves false when the removal failed and the line is still in the
   * composition. `CompositionTab` keeps the confirmation dialog open on false:
   * closing it and moving focus would say the line is gone while the grid still
   * shows it, with only a toast disagreeing. The §4.4 composition lock refuses
   * a removal server-side.
   */
  removeLine: (lineId: string) => Promise<boolean>
  reorderLines: (orderedLineIds: readonly string[]) => Promise<void>
  /**
   * Resolves false when the write was refused or failed, exactly like
   * `updateLine`. Nothing is written on a refusal, so the footer's editor
   * re-seeds its draft from the stored weight when this resolves false.
   */
  setReferenceWeight: (weightG: number) => Promise<boolean>
  /**
   * The grid's ingredient search: raw materials AND pre-mixes in one list, each
   * marked, pre-mixes offered whatever their status (AC1).
   */
  searchCandidates: (query: string) => Promise<CompositionCandidate[]>
  /** The batches of `rawMaterialId` at the formula's site, matching `query` (AC20). */
  loadLotOptions: (rawMaterialId: string, query: string) => Promise<FormulaLineBatch[]>
}

/**
 * How long this window must have been AWAY before regaining focus re-reads the
 * pre-mix trees (MP-691 AC14/AC15 — see the listener below).
 *
 * 3 seconds, and the figure is the round trip it has to admit, not a guess at
 * attention: the invalidation exists for "open the pre-mix in a new tab, type
 * the percentage, come back", which cannot be done in less — the other tab has
 * to render, a cell has to take focus, a value has to be typed and committed.
 * Everything shorter is a bounce (alt-tab, devtools, another window) that
 * changed nothing and used to cost one `GET /v1/formulas/{id}/premix-tree` per
 * pre-mix line on the grid.
 */
const PREMIX_TREE_AWAY_MS = 3_000

/**
 * Owns the composition of one formula: its lines, the site-resolved data behind
 * them, the reference weight, and every mutation the grid can perform.
 *
 * It is called from the DETAIL PAGE rather than from inside the Composition tab:
 * the header shows the composition's reference weight, and Radix unmounts an
 * inactive tab's content, which would reload the whole grid on every return
 * from the History tab.
 *
 * `industrialSiteId` is a dependency of the load, not just a parameter: changing
 * the formula's site re-resolves every line's code and price, which is exactly
 * what the site-change requirement asks for. It is `""` until the formula itself
 * has loaded, and the hook stays idle until then.
 */
export function useFormulaComposition(
  formulaId: string,
  industrialSiteId: string,
): UseFormulaCompositionResult {
  const [lines, setLines] = React.useState<FormulaLine[]>([])
  // Only ever shown for the moment before the first load resolves, and the tab
  // renders its skeleton over that; the served composition carries its own
  // weight. 100 g is the product default.
  const [referenceWeightG, setReferenceWeightG] = React.useState(100)
  const [siteDataById, setSiteDataById] = React.useState<ReadonlyMap<string, RawMaterialSiteData>>(
    new Map(),
  )
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  /**
   * The lines as last written to state — what `updateLine` merges a patch into.
   * A ref, because a write queued behind another must read the lines as they
   * are when it RUNS, not as they were when the closure was created.
   */
  const linesRef = React.useRef<FormulaLine[]>([])

  /**
   * Every mutation runs after the previous one has settled.
   *
   * THE LINE ENDPOINT IS A FULL REPLACEMENT, and that is why. `updateLine` sends
   * the whole line, merged from the last loaded copy; two edits of the same line
   * in flight together — a phase committed with Enter while the formulator has
   * already typed into the Lot cell — would each send the other's field as it
   * was, and the second response would silently undo the first. Queued, the
   * second edit merges into the line the first one returned. A refused or failed
   * write does not break the chain.
   */
  const writeQueueRef = React.useRef<Promise<unknown>>(Promise.resolve())
  const enqueue = React.useCallback(<T,>(task: () => Promise<T>): Promise<T> => {
    const run = writeQueueRef.current.then(task, task)
    writeQueueRef.current = run.catch(() => undefined)
    return run
  }, [])

  /**
   * The site data already resolved, and the site it was resolved for.
   *
   * Site data is a function of (raw material, industrial site) and of nothing
   * else, so a percentage, lot, reorder or reference-weight edit cannot change
   * it. Caching it here is what keeps `apply` from putting a whole-grid
   * `POST /v1/raw-materials/site-data` next to every line write.
   */
  const resolvedRef = React.useRef<{
    siteId: string
    byId: ReadonlyMap<string, RawMaterialSiteData>
  }>({ siteId: "", byId: new Map() })

  /**
   * Returns the site data for a set of lines, resolving only what is missing.
   *
   * Kept separate from the lines themselves so a line never carries a
   * denormalised price: the same line renders differently at a different site.
   * A different site drops the cache and re-resolves everything; the same site
   * with no new material returns the SAME map instance, so `setSiteDataById`
   * bails out instead of re-rendering.
   */
  const ensureSiteData = React.useCallback(
    async (
      currentLines: readonly FormulaLine[],
      siteId: string,
    ): Promise<ReadonlyMap<string, RawMaterialSiteData>> => {
      const cached = resolvedRef.current
      const base = cached.siteId === siteId ? cached.byId : new Map<string, RawMaterialSiteData>()
      const missing = new Set<string>()
      for (const line of currentLines) {
        const id = line.rawMaterialId
        if (id === null || base.has(id)) continue
        missing.add(id)
      }
      const missingIds = [...missing]
      if (cached.siteId === siteId && missingIds.length === 0) return base
      const resolved = await resolveRawMaterialSiteData(missingIds, siteId)
      const next = new Map(base)
      for (const entry of resolved) next.set(entry.rawMaterialId, entry)
      resolvedRef.current = { siteId, byId: next }
      return next
    },
    [],
  )

  /**
   * Orders every state write, load OR mutation, BY ISSUE TIME: a run writes
   * `lines` / `referenceWeightG` / `siteDataById` only if no later-issued run
   * has already written them.
   *
   * Mutations are serialised by `enqueue`, but a load is not — changing the
   * formula's site issues a load while a write may still be in flight — so the
   * two still need one clock.
   *
   * `issuedWriteIdRef` is incremented by each run as its FIRST statement, before
   * it awaits anything, which makes the id an issue order rather than an arrival
   * order. `appliedWriteIdRef` is the highest id that actually REACHED state, and
   * it is what a run compares itself against: a refused mutation writes nothing,
   * so it must not supersede an older successful write still resolving.
   */
  const issuedWriteIdRef = React.useRef(0)
  const appliedWriteIdRef = React.useRef(0)

  /**
   * Identifies the newest LOAD, which owns the `loading` flag. Kept separate
   * from the two write ids on purpose: a mutation supersedes a load's state
   * write but must not take its `setLoading(false)` with it, or a load
   * overtaken mid-flight would leave the tab on its skeleton for good.
   */
  const loadIdRef = React.useRef(0)

  /**
   * Writes a composition and its site data to state, and to `linesRef`.
   *
   * ONE SERVED LIST, AND THIS HOOK IS ITS ONLY OWNER (MP-691 backend stage).
   * Every line arrives complete — its pre-mix reference, that pre-mix's code and
   * name, and the "Not included" pair included — so there is nothing to merge
   * over it: a second source of line fields would give the grid two owners and
   * two orderings of the same list. `sortOrder` IS the flat position and is set
   * by the api layer from the served order.
   */
  const commit = React.useCallback(
    (composition: FormulaComposition, resolved: ReadonlyMap<string, RawMaterialSiteData>) => {
      linesRef.current = composition.lines
      setLines(composition.lines)
      setReferenceWeightG(composition.referenceWeightG)
      setSiteDataById(resolved)
    },
    [],
  )

  /**
   * Applies a composition returned by the api, resolving any new material's site
   * data. `writeId` is taken by the CALLER, before it issues its api call — see
   * `issuedWriteIdRef`.
   */
  const apply = React.useCallback(
    async (composition: FormulaComposition, writeId: number) => {
      const resolved = await ensureSiteData(composition.lines, industrialSiteId)
      // A run issued after this one has already written state: this result is
      // older than what is on screen, whatever order the two responses arrived in.
      if (writeId <= appliedWriteIdRef.current) return
      appliedWriteIdRef.current = writeId
      commit(composition, resolved)
    },
    [ensureSiteData, industrialSiteId, commit],
  )

  const refetch = React.useCallback(async () => {
    // Two ids: this load owns `loading` under `loadIdRef`, and it competes with
    // mutations for the data under `issuedWriteIdRef`. Both are taken here,
    // before anything is awaited.
    const runId = (loadIdRef.current += 1)
    const writeId = (issuedWriteIdRef.current += 1)
    // Both ids are required: the formula id addresses the composition, the site
    // id resolves its prices. Either missing means the page is still loading.
    if (formulaId.length === 0 || industrialSiteId.length === 0) {
      setLoading(false)
      return
    }
    setLoading(true)
    try {
      const composition = await getFormulaComposition(formulaId)
      const resolved = await ensureSiteData(composition.lines, industrialSiteId)
      if (loadIdRef.current !== runId) return
      if (writeId > appliedWriteIdRef.current) {
        appliedWriteIdRef.current = writeId
        commit(composition, resolved)
      }
      setError(null)
    } catch (e: unknown) {
      if (loadIdRef.current !== runId) return
      setError(apiError(e, "Load failed"))
    } finally {
      if (loadIdRef.current === runId) setLoading(false)
    }
  }, [formulaId, industrialSiteId, ensureSiteData, commit])

  React.useEffect(() => {
    void refetch()
    // Superseding both run ids on cleanup is the same guard the retry uses: a
    // load or mutation started by an unmounted or re-run effect never writes to
    // state. Claiming a FRESH id as applied is what supersedes them — every run
    // still in flight was issued earlier, so every one of them now compares as
    // older and returns without touching state.
    return () => {
      loadIdRef.current += 1
      appliedWriteIdRef.current = (issuedWriteIdRef.current += 1)
    }
  }, [refetch])

  // Derived during render, never assigned in an effect.
  const summary = React.useMemo(() => summariseComposition(lines), [lines])
  const groups = React.useMemo(
    () => groupByPhase(lines, summary.qspPercent),
    [lines, summary.qspPercent],
  )
  /**
   * The resolved pre-mix trees, and the site they were resolved for.
   *
   * A tree is a function of (pre-mix, industrial site) and of nothing else IN
   * THIS FORMULA — the SAME shape as `resolvedRef` for site data, and for the
   * same reason: a percentage, lot, reorder or reference-weight edit here
   * cannot change one, and re-resolving per mutation would put a tree fetch
   * next to every line write. Changing the formula's site drops the cache and
   * re-resolves everything, which is exactly the behaviour AC3 asks for.
   *
   * What CAN change one is an edit to the pre-mix itself, somewhere else — so
   * the cache is keyed on `refreshes` as well, and returning to this tab bumps
   * it (see `treeRefreshes` below).
   */
  const treeCacheRef = React.useRef<{
    siteId: string
    /** The `treeRefreshes` value this cache was filled at — see below. */
    refreshes: number
    byId: Map<string, PremixTree>
  }>({
    siteId: "",
    refreshes: 0,
    byId: new Map(),
  })
  const [premixTreeById, setPremixTreeById] = React.useState<ReadonlyMap<string, PremixTree>>(
    new Map(),
  )

  /**
   * Bumped to make the effect below re-resolve every tree it holds.
   *
   * THE CACHE HAS TO HAVE A WAY OUT (MP-691 AC14/AC15). A tree is a function of
   * (pre-mix, site), but the PRE-MIX ITSELF can change while this page is open:
   * the formula panel's "Open full page" link is the designed path from the
   * line's own "an ingredient of this pre-mix has no percentage" note to the
   * pre-mix that has to be fixed, in a NEW TAB. Without this, the formulator
   * types the percentage, comes back, and the note, the price and the (+)
   * detail all still read the old tree until a hard reload — a warning that
   * cannot acknowledge being acted on, which is the one thing that teaches a
   * reader to ignore it.
   *
   * IT IS RETURNED FROM THIS HOOK (`premixTreeRefreshes`) so the formula panel
   * re-reads on the same signal; the grid and the panel can otherwise show the
   * same pre-mix with different figures side by side.
   */
  const [treeRefreshes, setTreeRefreshes] = React.useState(0)

  /** Whether anything on this page reads a tree at all. */
  const hasPremixLines = React.useMemo(() => lines.some(isPremixLine), [lines])

  // Returning to this tab is the cheapest honest signal that the pre-mix may
  // have been edited elsewhere, and it is exactly the AC14 round trip: the
  // panel's link opens a new tab, the edit happens there, and coming back
  // raises `focus` here. Nothing is cleared — the effect below re-reads and
  // replaces, so the grid keeps showing the figures it has while it does.
  //
  // WHAT THIS LISTENER ACTUALLY DOES, since a bump re-reads EVERY tree on the
  // page and each read is a whole `GET /v1/formulas/{id}/premix-tree`: it
  // invalidates only when the window had LOST focus first and stayed away for at
  // least `PREMIX_TREE_AWAY_MS`. A plain `focus` listener fired on every alt-tab,
  // every click back from devtools and every return from another window — six
  // pre-mix lines meant six reads per bounce, with no user action on this page.
  // The pairing it exists for cannot be quicker than the threshold: the
  // formulator has to focus a cell in the other tab, type a percentage and leave
  // it before coming back. Below the threshold nothing can have changed, so
  // nothing is re-read; a reload resolves every tree from scratch as it always
  // did, and the grid keeps the figures it has either way.
  //
  // Only while a pre-mix line is actually on the grid, so a composition with
  // none neither listens nor re-renders when the window is focused.
  React.useEffect(() => {
    if (!hasPremixLines) return
    // Null until this window has actually been left: the `focus` raised by the
    // page's own first paint, or by a click inside it, follows no blur and must
    // not invalidate anything.
    let blurredAt: number | null = null
    const onBlur = () => {
      blurredAt = Date.now()
    }
    const onFocus = () => {
      const leftAt = blurredAt
      blurredAt = null
      if (leftAt === null) return
      if (Date.now() - leftAt < PREMIX_TREE_AWAY_MS) return
      setTreeRefreshes((n) => n + 1)
    }
    window.addEventListener("blur", onBlur)
    window.addEventListener("focus", onFocus)
    return () => {
      window.removeEventListener("blur", onBlur)
      window.removeEventListener("focus", onFocus)
    }
  }, [hasPremixLines])

  // Resolving a tree is talking to an async source, which is what an effect is
  // for — the price and total maps below are derived during render from its
  // result. It reads only what is missing, and when there is nothing to read and
  // nothing to drop it touches no state at all, so a re-render of this hook for
  // any other reason costs nothing here.
  React.useEffect(() => {
    if (industrialSiteId.length === 0) return
    const wanted = new Set<string>()
    for (const line of lines) {
      if (isPremixLine(line)) {
        wanted.add(line.premixFormulaId)
      }
    }
    const cached = treeCacheRef.current
    const sameSite = cached.siteId === industrialSiteId
    // A refresh is the one case that re-reads what the cache already holds.
    const stale = cached.refreshes !== treeRefreshes
    /*
      WHAT THE MERGE STARTS FROM — everything already resolved for THIS site
      THAT THE GRID STILL ASKS ABOUT. A site change drops the lot (AC3: another
      site is another set of figures), while a refresh KEEPS it and re-reads over
      the top, so a tree whose re-read fails goes on showing the answer it had
      instead of losing its price and its verdict because the window happened to
      regain focus.

      IT IS PRUNED TO `wanted`, which is the one thing it did not use to be:
      deleting a pre-mix line left that pre-mix's tree in the cache and in state
      for the rest of the session. Nothing read it — the price, total and warning
      maps are all keyed off the LINES — so it was dead state, but it was also
      re-read in full on every invalidation below.
    */
    const retained = new Map<string, PremixTree>()
    if (sameSite) {
      for (const [premixFormulaId, tree] of cached.byId) {
        if (wanted.has(premixFormulaId)) retained.set(premixFormulaId, tree)
      }
    }
    /** True when the prune above actually dropped a tree the cache was holding. */
    const pruned = sameSite && retained.size !== cached.byId.size
    // What must actually be read: everything when the cache cannot be trusted,
    // and otherwise only what it does not hold.
    const missing =
      sameSite && !stale ? [...wanted].filter((id) => !retained.has(id)) : [...wanted]
    if (missing.length === 0) {
      // Nothing to read. Either there is nothing to do at all, or the only
      // change is a prune (or a site change that left no pre-mix line) — which
      // still has to be committed, or the dropped trees would stay in state.
      if (sameSite && !stale && !pruned) return
      treeCacheRef.current = { siteId: industrialSiteId, refreshes: treeRefreshes, byId: retained }
      setPremixTreeById(retained)
      return
    }
    let cancelled = false
    /*
      ONE TREE PER READ, SETTLED ON ITS OWN. `Promise.all` would reject the
      whole batch on the first failure: `getPremixTree` maps 404 to null but
      rethrows a 500 or a dropped connection, so one bad pre-mix left the map
      empty, took the AC15 cause note off EVERY pre-mix line on the page
      (silently — unlike the price cell, which at least says "pre-mix price not
      resolved"), discarded the trees that had already resolved, and raised an
      unhandled rejection on top.

      Each read now carries its own `catch`, so a failure is one missing entry:
      that line keeps its "price not resolved" cell and gets no verdict, and
      every other line is unaffected. `null` already means "no tree" here — a
      404 maps to it — so the merge below needs no second case.
    */
    const settle = (id: string) =>
      getPremixTree(id, industrialSiteId).catch(() => null)
    void Promise.all(missing.map(settle)).then((trees) => {
      if (cancelled) return
      const next = new Map(retained)
      for (const tree of trees) {
        if (tree !== null) next.set(tree.premixFormulaId, tree)
      }
      treeCacheRef.current = { siteId: industrialSiteId, refreshes: treeRefreshes, byId: next }
      setPremixTreeById(next)
    })
    return () => {
      cancelled = true
    }
  }, [lines, industrialSiteId, treeRefreshes])

  /**
   * One verdict per PREMIX line, derived during render so the row's Price cell
   * and the cost footer read the very same value (AC4). A line whose tree has
   * not resolved yet gets a verdict too — "not resolved" is a state the user can
   * read, not an empty cell.
   */
  const premixPriceByLineId = React.useMemo(() => {
    const byLineId = new Map<string, PremixLinePrice>()
    for (const line of lines) {
      if (!isPremixLine(line)) continue
      const tree = premixTreeById.get(line.premixFormulaId)
      byLineId.set(
        line.id,
        tree === undefined
          ? { priced: false, reason: "pre-mix price not resolved" }
          : premixLinePricePerKg(tree),
      )
    }
    return byLineId
  }, [lines, premixTreeById])

  /** The pre-mix's own total per line — what the AC5 warning keys on. */
  const premixTotalByLineId = React.useMemo(() => {
    const byLineId = new Map<string, number>()
    for (const line of lines) {
      if (!isPremixLine(line)) continue
      const tree = premixTreeById.get(line.premixFormulaId)
      if (tree !== undefined) byLineId.set(line.id, tree.totalPercent)
    }
    return byLineId
  }, [lines, premixTreeById])

  const cost = React.useMemo(
    () => estimateCost(lines, siteDataById, referenceWeightG, summary, premixPriceByLineId),
    [lines, siteDataById, referenceWeightG, summary, premixPriceByLineId],
  )

  // Every mutation takes its write id on its FIRST line, before it waits for the
  // queue or the api, so mutations and loads are ordered by one clock. See
  // `issuedWriteIdRef` and `writeQueueRef`.

  const addLine = React.useCallback(
    (afterLineId: string | null, phase: string): Promise<string | null> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        try {
          const { composition, createdId } = await addFormulaLine(formulaId, afterLineId, phase)
          await apply(composition, writeId)
          return createdId
        } catch (err: unknown) {
          toast.error(apiErrorMessage(err, "Could not add the row"))
          return null
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  // A LINE THAT REFERENCES A PRE-MIX IS CREATED THE WAY ANY OTHER FILLED LINE IS
  // (MP-691 backend stage): `addLine` above inserts the empty row and the
  // formulator picks the pre-mix in its Raw material cell, which is `updateLine`
  // below — one write, one place every pre-mix rule is applied. There is
  // deliberately no second add: the `premixFormulaId` the line POST also accepts
  // has no call site in the grid, which creates the row first.

  const updateLine = React.useCallback(
    (lineId: string, patch: UpdateFormulaLinePatch): Promise<boolean> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        // Read when the write RUNS, after every earlier write has landed: the
        // endpoint replaces the whole line, so this is the copy it is merged into.
        const current = linesRef.current.find((line) => line.id === lineId)
        // Removed while this edit waited in the queue: there is nothing to write.
        if (!current) return false

        // EVERY PATCH IS ONE WRITE, MP-691's three fields included (backend
        // stage). `premixFormulaId`, `notIncluded` and `notIncludedLevel` travel
        // in the same full-replacement body as the phase, the percentage and the
        // lot pair, so the AC7 swap — a patch naming both references, which is
        // what `CompositionTab` sends — is settled server-side in one call and
        // can never half-apply. A rule refusal arrives as the `refused` outcome
        // below, with the server's own sentence.
        try {
          const result = await updateFormulaLine(formulaId, current, patch)
          if (result.outcome === "refused") {
            // The server's own message, shown verbatim. Nothing was written, so
            // the `false` below is what tells the caller to put its cell back.
            toast.error(result.message)
            return false
          }
          await apply(result.composition, writeId)
          return true
        } catch (err: unknown) {
          toast.error(apiErrorMessage(err, "Could not save the change"))
          return false
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  const moveLine = React.useCallback(
    (lineId: string, phase: string, afterLineId: string | null): Promise<void> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        try {
          await apply(await moveFormulaLine(formulaId, lineId, phase, afterLineId), writeId)
        } catch (err: unknown) {
          toast.error(apiErrorMessage(err, "Could not move the row"))
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  const removeLine = React.useCallback(
    (lineId: string): Promise<boolean> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        // ONE REMOVAL FOR BOTH KINDS OF LINE (MP-691 backend stage): a pre-mix
        // line is a composition line, so the existing line DELETE removes it —
        // and now also reconciles the pre-mix usage record the §4.5 impact alert
        // counts (AC10).
        try {
          await apply(await removeFormulaLine(formulaId, lineId), writeId)
          return true
        } catch (err: unknown) {
          // The boolean is what keeps the confirmation dialog open: a failure
          // that closed it would move focus to the "next" row as though the
          // deletion had happened, leaving only the toast to say otherwise.
          toast.error(apiErrorMessage(err, "Could not remove the row"))
          return false
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  const reorderLines = React.useCallback(
    (orderedLineIds: readonly string[]): Promise<void> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        try {
          await apply(await reorderFormulaLines(formulaId, orderedLineIds), writeId)
        } catch (err: unknown) {
          toast.error(apiErrorMessage(err, "Could not reorder the rows"))
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  const setReferenceWeight = React.useCallback(
    (weightG: number): Promise<boolean> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        try {
          const result = await updateCompositionReferenceWeight(formulaId, weightG)
          if (result.outcome === "refused") {
            // The server's reason — the bound, or the composition lock — rather
            // than a generic failure. `false` puts the footer's editor back.
            toast.error(result.message)
            return false
          }
          await apply(result.composition, writeId)
          return true
        } catch (err: unknown) {
          toast.error(apiErrorMessage(err, "Could not update the reference weight"))
          return false
        }
      })
    },
    [formulaId, apply, enqueue],
  )

  /**
   * Takes its write id and goes through the same queue as every mutation, for
   * the same reason: the composition it carries was produced by a write of its
   * own, so it must not overtake a line edit still settling, nor be overtaken by
   * an older response that arrives after it.
   */
  const adoptComposition = React.useCallback(
    (composition: FormulaComposition): Promise<void> => {
      const writeId = (issuedWriteIdRef.current += 1)
      return enqueue(async () => {
        try {
          await apply(composition, writeId)
        } catch (err: unknown) {
          // Only `ensureSiteData` can reject here; the composition itself is
          // already in hand. The grid keeps the lines it has and says so once.
          toast.error(apiErrorMessage(err, "Could not refresh the composition"))
        }
      })
    },
    [apply, enqueue],
  )

  const searchCandidates = React.useCallback(
    (query: string) => searchCompositionCandidates(query, industrialSiteId),
    [industrialSiteId],
  )

  const loadLotOptions = React.useCallback(
    (rawMaterialId: string, query: string) =>
      listFormulaLineLotOptions(rawMaterialId, industrialSiteId, query),
    [industrialSiteId],
  )

  return {
    lines,
    groups,
    siteDataById,
    industrialSiteId,
    referenceWeightG,
    summary,
    cost,
    premixTreeById,
    premixPriceByLineId,
    premixTotalByLineId,
    premixTreeRefreshes: treeRefreshes,
    loading,
    error,
    refetch,
    adoptComposition,
    addLine,
    updateLine,
    moveLine,
    removeLine,
    reorderLines,
    setReferenceWeight,
    searchCandidates,
    loadLotOptions,
  }
}
