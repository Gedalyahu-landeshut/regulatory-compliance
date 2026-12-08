"use client"

import {
  createContext,
  useContext,
  useReducer,
  useCallback,
  useMemo,
  type ReactNode,
} from "react"
import type {
  Trial,
  FormulaItem,
  PhaseInfo,
  WorkspaceState,
  WorkspaceTab,
  AddItemPayload,
  UpdateItemPayload,
  MoveItemPayload,
  RawMaterialSearchResult,
  Brand,
  Project,
  FormulationRoute,
  Site,
  Batch,
} from "../types"
import {
  MOCK_TRIAL,
  MOCK_BRANDS,
  MOCK_PROJECTS,
  MOCK_ROUTES,
  MOCK_SITES,
  MOCK_BATCHES,
  calculateTrialTotals,
  calculatePhaseTotals,
} from "../lib/mock-data"

// ============================================
// ACTION TYPES
// ============================================

type WorkspaceAction =
  // Hierarchy selection
  | { type: "SELECT_BRAND"; payload: string | null }
  | { type: "SELECT_PROJECT"; payload: string | null }
  | { type: "SELECT_ROUTE"; payload: string | null }
  | { type: "SELECT_SITE"; payload: string | null }
  | { type: "SELECT_TRIAL"; payload: string | null }
  | { type: "SELECT_BATCH"; payload: string | null }
  // Trial operations
  | { type: "SET_TRIAL"; payload: Trial }
  | { type: "ADD_ITEM"; payload: AddItemPayload }
  | { type: "UPDATE_ITEM"; payload: UpdateItemPayload }
  | { type: "DELETE_ITEM"; payload: string }
  | { type: "MOVE_ITEM"; payload: MoveItemPayload }
  | { type: "TOGGLE_PHASE"; payload: string }
  | { type: "SET_SELECTED_PHASE"; payload: string | null }
  | { type: "SET_EDITING_ITEM"; payload: string | null }
  | { type: "TOGGLE_ITEM_EXPANSION"; payload: string }
  | { type: "OPEN_SEARCH"; payload: string | null }
  | { type: "CLOSE_SEARCH" }
  | { type: "TOGGLE_PANEL" }
  | { type: "SET_ACTIVE_TAB"; payload: "compliance" | "instructions" }
  | { type: "SET_WORKSPACE_TAB"; payload: WorkspaceTab }
  | { type: "UNDO" }
  | { type: "REDO" }
  | { type: "SET_LOADING"; payload: boolean }
  | { type: "SET_ERROR"; payload: string | null }
  | { type: "MARK_DIRTY" }
  | { type: "MARK_CLEAN" }
  // Compliance (EPIC 30)
  | { type: "OPEN_COMPLIANCE_MODAL" }
  | { type: "CLOSE_COMPLIANCE_MODAL" }
  | { type: "SELECT_BLACKLIST"; payload: string | null }

// ============================================
// INITIAL STATE
// ============================================

const initialState: WorkspaceState = {
  // Hierarchy selection (pre-selected based on MOCK_TRIAL)
  selectedBrandId: "brand-001",
  selectedProjectId: "proj-001",
  selectedRouteId: "route-001",
  selectedSiteId: "site-paris",
  selectedTrialId: "trial-001",
  selectedBatchId: null,
  // Hierarchy data
  brands: MOCK_BRANDS,
  projects: MOCK_PROJECTS,
  routes: MOCK_ROUTES,
  sites: MOCK_SITES,
  trials: [MOCK_TRIAL],
  batches: MOCK_BATCHES,
  // Current trial
  trial: MOCK_TRIAL,
  isLoading: false,
  isSaving: false,
  isDirty: false,
  error: null,
  // UI State
  activeWorkspaceTab: "trial",
  selectedPhase: null,
  expandedItems: new Set<string>(),
  editingItemId: null,
  isSearchOpen: false,
  searchTargetPhase: null,
  isPanelOpen: false,
  activeTab: "instructions",
  // History
  history: [MOCK_TRIAL],
  historyIndex: 0,
  // Compliance (EPIC 30)
  isComplianceModalOpen: false,
  selectedBlacklistId: "bl-clarins",
  // UI Helpers
  lastAddedItemId: null,
}

// ============================================
// REDUCER
// ============================================

function workspaceReducer(
  state: WorkspaceState,
  action: WorkspaceAction
): WorkspaceState {
  switch (action.type) {
    // ============================================
    // HIERARCHY SELECTION
    // ============================================
    case "SELECT_BRAND": {
      return {
        ...state,
        selectedBrandId: action.payload,
        // Reset children selections when parent changes
        selectedProjectId: null,
        selectedRouteId: null,
        selectedTrialId: null,
        selectedBatchId: null,
        trial: null,
      }
    }

    case "SELECT_PROJECT": {
      return {
        ...state,
        selectedProjectId: action.payload,
        // Reset children selections
        selectedRouteId: null,
        selectedTrialId: null,
        selectedBatchId: null,
        trial: null,
      }
    }

    case "SELECT_ROUTE": {
      return {
        ...state,
        selectedRouteId: action.payload,
        // Reset children selections
        selectedSiteId: null,
        selectedTrialId: null,
        selectedBatchId: null,
        trial: null,
      }
    }

    case "SELECT_SITE": {
      return {
        ...state,
        selectedSiteId: action.payload,
        // Reset children selections
        selectedTrialId: null,
        selectedBatchId: null,
        trial: null,
      }
    }

    case "SELECT_TRIAL": {
      // Find the trial in mock data
      const selectedTrial = state.trials.find((t) => t.id === action.payload) || null
      return {
        ...state,
        selectedTrialId: action.payload,
        selectedBatchId: null,
        trial: selectedTrial,
        history: selectedTrial ? [selectedTrial] : [],
        historyIndex: 0,
      }
    }

    case "SELECT_BATCH": {
      return {
        ...state,
        selectedBatchId: action.payload,
      }
    }

    // ============================================
    // TRIAL OPERATIONS
    // ============================================
    case "SET_TRIAL":
      return {
        ...state,
        trial: action.payload,
        history: [...state.history.slice(0, state.historyIndex + 1), action.payload],
        historyIndex: state.historyIndex + 1,
      }

    case "ADD_ITEM": {
      if (!state.trial) return state

      const { rawMaterial, phase, percentage, insertAfterItemId } = action.payload

      // Create new item
      const newItem: FormulaItem = {
        id: `item-${Date.now()}`,
        displayOrder: state.trial.items.length + 1,
        phase,
        phaseOrder: state.trial.items.filter((i) => i.phase === phase).length + 1,
        rawMaterialId: rawMaterial.id,
        rawMaterialCode: rawMaterial.code,
        rawMaterialName: rawMaterial.name,
        inciName: rawMaterial.inciName,
        percentage,
        costPerKg: rawMaterial.costPerKg,
        lineCost:
          rawMaterial.costPerKg !== null
            ? (percentage * rawMaterial.costPerKg) / 100
            : null,
        alerts: [],
        isPremix: false,
      }

      // Add alerts based on raw material properties
      if (rawMaterial.isBlacklisted) {
        newItem.alerts.push({
          id: `alert-${Date.now()}-bl`,
          type: "error",
          category: "blacklist",
          message: "This ingredient is blacklisted",
        })
      }
      if (rawMaterial.isCmr) {
        newItem.alerts.push({
          id: `alert-${Date.now()}-cmr`,
          type: "error",
          category: "cmr",
          message: "CMR substance detected",
        })
      }
      if (rawMaterial.hasRestrictions) {
        newItem.alerts.push({
          id: `alert-${Date.now()}-rst`,
          type: "warning",
          category: "restricted",
          message: "Ingredient has usage restrictions",
        })
      }
      if (rawMaterial.costPerKg === null) {
        newItem.alerts.push({
          id: `alert-${Date.now()}-price`,
          type: "warning",
          category: "missing_price",
          message: "Price not available",
        })
      }

      // Insert item at correct position
      let newItems: FormulaItem[]
      if (insertAfterItemId) {
        const insertIndex = state.trial.items.findIndex(
          (i) => i.id === insertAfterItemId
        )
        newItems = [
          ...state.trial.items.slice(0, insertIndex + 1),
          newItem,
          ...state.trial.items.slice(insertIndex + 1),
        ]
      } else {
        // Add at end of phase
        const phaseItems = state.trial.items.filter((i) => i.phase === phase)
        const lastPhaseItem = phaseItems[phaseItems.length - 1]
        if (lastPhaseItem) {
          const insertIndex = state.trial.items.findIndex(
            (i) => i.id === lastPhaseItem.id
          )
          newItems = [
            ...state.trial.items.slice(0, insertIndex + 1),
            newItem,
            ...state.trial.items.slice(insertIndex + 1),
          ]
        } else {
          newItems = [...state.trial.items, newItem]
        }
      }

      // Recalculate display orders and phase orders
      newItems = recalculateOrders(newItems)

      // Calculate new totals
      const totals = calculateTrialTotals(newItems, state.trial.batchSize)
      const phases = calculatePhaseTotals(newItems)

      const updatedTrial: Trial = {
        ...state.trial,
        items: newItems,
        phases,
        ...totals,
        modifiedDate: new Date().toISOString(),
      }

      return {
        ...state,
        trial: updatedTrial,
        isDirty: true,
        history: [...state.history.slice(0, state.historyIndex + 1), updatedTrial],
        historyIndex: state.historyIndex + 1,
        lastAddedItemId: newItem.id,
      }
    }

    case "UPDATE_ITEM": {
      if (!state.trial) return state

      const { itemId, updates } = action.payload
      const newItems = state.trial.items.map((item) => {
        if (item.id !== itemId) return item

        const updatedItem = { ...item, ...updates }

        // Recalculate line cost if percentage changed
        if (updates.percentage !== undefined && item.costPerKg !== null) {
          updatedItem.lineCost = (updates.percentage * item.costPerKg) / 100
        }

        // Check for percentage exceeded alert
        if (updates.percentage !== undefined) {
          updatedItem.alerts = updatedItem.alerts.filter(
            (a) => a.category !== "percentage_exceeded"
          )
          if (updates.percentage > 100) {
            updatedItem.alerts.push({
              id: `alert-${Date.now()}-pct`,
              type: "error",
              category: "percentage_exceeded",
              message: "Percentage exceeds 100%",
            })
          }
        }

        return updatedItem
      })

      // Recalculate if phase changed
      const finalItems =
        updates.phase !== undefined ? recalculateOrders(newItems) : newItems

      const totals = calculateTrialTotals(finalItems, state.trial.batchSize)
      const phases = calculatePhaseTotals(finalItems)

      const updatedTrial: Trial = {
        ...state.trial,
        items: finalItems,
        phases,
        ...totals,
        modifiedDate: new Date().toISOString(),
      }

      return {
        ...state,
        trial: updatedTrial,
        isDirty: true,
        editingItemId: null,
        history: [...state.history.slice(0, state.historyIndex + 1), updatedTrial],
        historyIndex: state.historyIndex + 1,
      }
    }

    case "DELETE_ITEM": {
      if (!state.trial) return state

      const newItems = recalculateOrders(
        state.trial.items.filter((item) => item.id !== action.payload)
      )

      const totals = calculateTrialTotals(newItems, state.trial.batchSize)
      const phases = calculatePhaseTotals(newItems)

      const updatedTrial: Trial = {
        ...state.trial,
        items: newItems,
        phases,
        ...totals,
        modifiedDate: new Date().toISOString(),
      }

      return {
        ...state,
        trial: updatedTrial,
        isDirty: true,
        history: [...state.history.slice(0, state.historyIndex + 1), updatedTrial],
        historyIndex: state.historyIndex + 1,
      }
    }

    case "MOVE_ITEM": {
      if (!state.trial) return state

      const { itemId, toPhase, toIndex } = action.payload
      const itemToMove = state.trial.items.find((i) => i.id === itemId)
      if (!itemToMove) return state

      // Remove item from current position
      const itemsWithoutMoved = state.trial.items.filter((i) => i.id !== itemId)

      // Update phase and insert at new position
      const updatedItem = { ...itemToMove, phase: toPhase }

      // Find items in target phase and insert at correct index
      const phaseItems = itemsWithoutMoved.filter((i) => i.phase === toPhase)
      const insertGlobalIndex =
        toIndex >= phaseItems.length
          ? itemsWithoutMoved.findIndex(
            (i) => i.id === phaseItems[phaseItems.length - 1]?.id
          ) + 1
          : itemsWithoutMoved.findIndex((i) => i.id === phaseItems[toIndex]?.id)

      const newItems = [
        ...itemsWithoutMoved.slice(0, Math.max(0, insertGlobalIndex)),
        updatedItem,
        ...itemsWithoutMoved.slice(Math.max(0, insertGlobalIndex)),
      ]

      const reorderedItems = recalculateOrders(newItems)
      const totals = calculateTrialTotals(reorderedItems, state.trial.batchSize)
      const phases = calculatePhaseTotals(reorderedItems)

      const updatedTrial: Trial = {
        ...state.trial,
        items: reorderedItems,
        phases,
        ...totals,
        modifiedDate: new Date().toISOString(),
      }

      return {
        ...state,
        trial: updatedTrial,
        isDirty: true,
        history: [...state.history.slice(0, state.historyIndex + 1), updatedTrial],
        historyIndex: state.historyIndex + 1,
      }
    }

    case "TOGGLE_PHASE": {
      if (!state.trial) return state

      const updatedPhases = state.trial.phases.map((phase) =>
        phase.name === action.payload
          ? { ...phase, isCollapsed: !phase.isCollapsed }
          : phase
      )

      return {
        ...state,
        trial: { ...state.trial, phases: updatedPhases },
      }
    }

    case "SET_SELECTED_PHASE":
      return { ...state, selectedPhase: action.payload }

    case "SET_EDITING_ITEM":
      return { ...state, editingItemId: action.payload }

    case "TOGGLE_ITEM_EXPANSION": {
      const newExpanded = new Set(state.expandedItems)
      if (newExpanded.has(action.payload)) {
        newExpanded.delete(action.payload)
      } else {
        newExpanded.add(action.payload)
      }
      return { ...state, expandedItems: newExpanded }
    }

    case "OPEN_SEARCH":
      return {
        ...state,
        isSearchOpen: true,
        searchTargetPhase: action.payload,
      }

    case "CLOSE_SEARCH":
      return {
        ...state,
        isSearchOpen: false,
        searchTargetPhase: null,
      }

    case "TOGGLE_PANEL":
      return { ...state, isPanelOpen: !state.isPanelOpen }

    case "SET_ACTIVE_TAB":
      return { ...state, activeTab: action.payload }

    case "SET_WORKSPACE_TAB":
      return { ...state, activeWorkspaceTab: action.payload }

    case "UNDO": {
      if (state.historyIndex <= 0) return state
      const newIndex = state.historyIndex - 1
      return {
        ...state,
        trial: state.history[newIndex],
        historyIndex: newIndex,
        isDirty: newIndex !== 0,
      }
    }

    case "REDO": {
      if (state.historyIndex >= state.history.length - 1) return state
      const newIndex = state.historyIndex + 1
      return {
        ...state,
        trial: state.history[newIndex],
        historyIndex: newIndex,
        isDirty: true,
      }
    }

    case "SET_LOADING":
      return { ...state, isLoading: action.payload }

    case "SET_ERROR":
      return { ...state, error: action.payload }

    case "MARK_DIRTY":
      return { ...state, isDirty: true }

    case "MARK_CLEAN":
      return { ...state, isDirty: false }

    // ============================================
    // COMPLIANCE (EPIC 30)
    // ============================================
    case "OPEN_COMPLIANCE_MODAL":
      return { ...state, isComplianceModalOpen: true }

    case "CLOSE_COMPLIANCE_MODAL":
      return { ...state, isComplianceModalOpen: false }

    case "SELECT_BLACKLIST":
      return { ...state, selectedBlacklistId: action.payload }

    default:
      return state
  }
}

// ============================================
// HELPER FUNCTIONS
// ============================================

function recalculateOrders(items: FormulaItem[]): FormulaItem[] {
  // Group by phase and recalculate orders
  const phaseGroups = new Map<string, FormulaItem[]>()

  items.forEach((item) => {
    const group = phaseGroups.get(item.phase) || []
    group.push(item)
    phaseGroups.set(item.phase, group)
  })

  let displayOrder = 1
  const result: FormulaItem[] = []

  // Sort phases alphabetically and process
  const sortedPhases = Array.from(phaseGroups.keys()).sort()

  sortedPhases.forEach((phase) => {
    const phaseItems = phaseGroups.get(phase) || []
    phaseItems.forEach((item, phaseOrder) => {
      result.push({
        ...item,
        displayOrder,
        phaseOrder: phaseOrder + 1,
      })
      displayOrder++
    })
  })

  return result
}

// ============================================
// CONTEXT
// ============================================

interface WorkspaceContextValue {
  state: WorkspaceState
  // Hierarchy selection actions
  selectBrand: (brandId: string | null) => void
  selectProject: (projectId: string | null) => void
  selectRoute: (routeId: string | null) => void
  selectSite: (siteId: string | null) => void
  selectTrial: (trialId: string | null) => void
  selectBatch: (batchId: string | null) => void
  // Trial actions
  addItem: (payload: AddItemPayload) => void
  updateItem: (payload: UpdateItemPayload) => void
  deleteItem: (itemId: string) => void
  moveItem: (payload: MoveItemPayload) => void
  // UI actions
  togglePhase: (phaseName: string) => void
  setSelectedPhase: (phaseName: string | null) => void
  setEditingItem: (itemId: string | null) => void
  toggleItemExpansion: (itemId: string) => void
  openSearch: (targetPhase?: string | null) => void
  closeSearch: () => void
  togglePanel: () => void
  setActiveTab: (tab: "compliance" | "instructions") => void
  setWorkspaceTab: (tab: WorkspaceTab) => void
  // History actions
  undo: () => void
  redo: () => void
  canUndo: boolean
  canRedo: boolean
  // Compliance (EPIC 30)
  openComplianceModal: () => void
  closeComplianceModal: () => void
  selectBlacklist: (blacklistId: string | null) => void
}

const WorkspaceContext = createContext<WorkspaceContextValue | null>(null)

// ============================================
// PROVIDER
// ============================================

interface WorkspaceProviderProps {
  children: ReactNode
}

export function WorkspaceProvider({ children }: WorkspaceProviderProps) {
  const [state, dispatch] = useReducer(workspaceReducer, initialState)

  // Hierarchy selection actions
  const selectBrand = useCallback((brandId: string | null) => {
    dispatch({ type: "SELECT_BRAND", payload: brandId })
  }, [])

  const selectProject = useCallback((projectId: string | null) => {
    dispatch({ type: "SELECT_PROJECT", payload: projectId })
  }, [])

  const selectRoute = useCallback((routeId: string | null) => {
    dispatch({ type: "SELECT_ROUTE", payload: routeId })
  }, [])

  const selectSite = useCallback((siteId: string | null) => {
    dispatch({ type: "SELECT_SITE", payload: siteId })
  }, [])

  const selectTrial = useCallback((trialId: string | null) => {
    dispatch({ type: "SELECT_TRIAL", payload: trialId })
  }, [])

  const selectBatch = useCallback((batchId: string | null) => {
    dispatch({ type: "SELECT_BATCH", payload: batchId })
  }, [])

  // Trial actions
  const addItem = useCallback((payload: AddItemPayload) => {
    dispatch({ type: "ADD_ITEM", payload })
  }, [])

  const updateItem = useCallback((payload: UpdateItemPayload) => {
    dispatch({ type: "UPDATE_ITEM", payload })
  }, [])

  const deleteItem = useCallback((itemId: string) => {
    dispatch({ type: "DELETE_ITEM", payload: itemId })
  }, [])

  const moveItem = useCallback((payload: MoveItemPayload) => {
    dispatch({ type: "MOVE_ITEM", payload })
  }, [])

  // UI actions
  const togglePhase = useCallback((phaseName: string) => {
    dispatch({ type: "TOGGLE_PHASE", payload: phaseName })
  }, [])

  const setSelectedPhase = useCallback((phaseName: string | null) => {
    dispatch({ type: "SET_SELECTED_PHASE", payload: phaseName })
  }, [])

  const setEditingItem = useCallback((itemId: string | null) => {
    dispatch({ type: "SET_EDITING_ITEM", payload: itemId })
  }, [])

  const toggleItemExpansion = useCallback((itemId: string) => {
    dispatch({ type: "TOGGLE_ITEM_EXPANSION", payload: itemId })
  }, [])

  const openSearch = useCallback((targetPhase: string | null = null) => {
    dispatch({ type: "OPEN_SEARCH", payload: targetPhase })
  }, [])

  const closeSearch = useCallback(() => {
    dispatch({ type: "CLOSE_SEARCH" })
  }, [])

  const togglePanel = useCallback(() => {
    dispatch({ type: "TOGGLE_PANEL" })
  }, [])

  const setActiveTab = useCallback((tab: "compliance" | "instructions") => {
    dispatch({ type: "SET_ACTIVE_TAB", payload: tab })
  }, [])

  const setWorkspaceTab = useCallback((tab: WorkspaceTab) => {
    dispatch({ type: "SET_WORKSPACE_TAB", payload: tab })
  }, [])

  // History actions
  const undo = useCallback(() => {
    dispatch({ type: "UNDO" })
  }, [])

  const redo = useCallback(() => {
    dispatch({ type: "REDO" })
  }, [])

  const canUndo = state.historyIndex > 0
  const canRedo = state.historyIndex < state.history.length - 1

  // Compliance (EPIC 30)
  const openComplianceModal = useCallback(() => {
    dispatch({ type: "OPEN_COMPLIANCE_MODAL" })
  }, [])

  const closeComplianceModal = useCallback(() => {
    dispatch({ type: "CLOSE_COMPLIANCE_MODAL" })
  }, [])

  const selectBlacklist = useCallback((blacklistId: string | null) => {
    dispatch({ type: "SELECT_BLACKLIST", payload: blacklistId })
  }, [])

  const value = useMemo(
    () => ({
      state,
      // Hierarchy selection
      selectBrand,
      selectProject,
      selectRoute,
      selectSite,
      selectTrial,
      selectBatch,
      // Trial actions
      addItem,
      updateItem,
      deleteItem,
      moveItem,
      // UI actions
      togglePhase,
      setSelectedPhase,
      setEditingItem,
      toggleItemExpansion,
      openSearch,
      closeSearch,
      togglePanel,
      setActiveTab,
      setWorkspaceTab,
      // History
      undo,
      redo,
      canUndo,
      canRedo,
      // Compliance
      openComplianceModal,
      closeComplianceModal,
      selectBlacklist,
    }),
    [
      state,
      selectBrand,
      selectProject,
      selectRoute,
      selectSite,
      selectTrial,
      selectBatch,
      addItem,
      updateItem,
      deleteItem,
      moveItem,
      togglePhase,
      setSelectedPhase,
      setEditingItem,
      toggleItemExpansion,
      openSearch,
      closeSearch,
      togglePanel,
      setActiveTab,
      setWorkspaceTab,
      undo,
      redo,
      canUndo,
      canRedo,
      openComplianceModal,
      closeComplianceModal,
      selectBlacklist,
    ]
  )

  return (
    <WorkspaceContext.Provider value={value}>
      {children}
    </WorkspaceContext.Provider>
  )
}

// ============================================
// HOOK
// ============================================

export function useWorkspace() {
  const context = useContext(WorkspaceContext)
  if (!context) {
    throw new Error("useWorkspace must be used within a WorkspaceProvider")
  }
  return context
}
