"use client"

import * as React from "react"
import { Check, ChevronsUpDown } from "lucide-react"
import type {
  SiteResponse,
  CreateSiteRequest,
  UpdateSiteRequest,
} from "@/domains/companies/types"
import { getCountries } from "@/domains/raw-materials/api/country-origins"
import type { Country } from "@/shared/types"
import { cn } from "@/shared/lib/utils"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"

interface SiteFormValues {
  siteName: string
  country: string
  city: string
  address: string
  zipCode: string
  stateRegion: string
  phoneNumber: string
  email: string
  chinaManufacturer: string
}

const EMPTY_FORM: SiteFormValues = {
  siteName: "",
  country: "",
  city: "",
  address: "",
  zipCode: "",
  stateRegion: "",
  phoneNumber: "",
  email: "",
  chinaManufacturer: "",
}

interface AddEditSiteDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingSite: SiteResponse | null
  onSubmit: (data: CreateSiteRequest | UpdateSiteRequest) => Promise<void>
}

export function AddEditSiteDialog({
  open,
  onOpenChange,
  editingSite,
  onSubmit,
}: AddEditSiteDialogProps) {
  const [form, setForm] = React.useState<SiteFormValues>(EMPTY_FORM)
  const [errors, setErrors] = React.useState<Partial<Record<keyof SiteFormValues, string>>>({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [countries, setCountries] = React.useState<Country[]>([])
  const [countryOpen, setCountryOpen] = React.useState(false)

  const mode = editingSite ? "edit" : "add"

  React.useEffect(() => {
    if (open) {
      if (editingSite) {
        setForm({
          siteName: editingSite.siteName || "",
          country: editingSite.country, // backend returns name; will be converted to code below
          city: editingSite.city,
          address: editingSite.address || "",
          zipCode: editingSite.zipCode || "",
          stateRegion: editingSite.stateRegion || "",
          phoneNumber: editingSite.phoneNumber || "",
          email: editingSite.email || "",
          chinaManufacturer: editingSite.chinaManufacturer || "",
        })
      } else {
        setForm(EMPTY_FORM)
      }
      setErrors({})

      if (countries.length === 0) {
        getCountries()
          .then((loaded) => {
            setCountries(loaded)
            if (editingSite) {
              const match = loaded.find((c) => c.name === editingSite.country)
              if (match) {
                setForm((prev) => ({ ...prev, country: match.code }))
              }
            }
          })
          .catch(() => {
            // Silently fail — user can still type manually if API is unavailable
          })
      } else if (editingSite) {
        // Countries already loaded — reverse-lookup name → code immediately
        const match = countries.find((c) => c.name === editingSite.country)
        if (match) {
          setForm((prev) => ({ ...prev, country: match.code }))
        }
      }
    }
  }, [open, editingSite, countries.length])

  const validate = (): boolean => {
    const e: Partial<Record<keyof SiteFormValues, string>> = {}
    if (!form.country.trim()) e.country = "Country is required"
    if (!form.city.trim()) e.city = "City is required"
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const handleSubmit = async () => {
    if (!validate()) return
    setIsSubmitting(true)
    try {
      const data: CreateSiteRequest = {
        siteName: form.siteName.trim() || undefined,
        country: form.country.trim(),
        city: form.city.trim(),
        address: form.address.trim() || undefined,
        zipCode: form.zipCode.trim() || undefined,
        stateRegion: form.stateRegion.trim() || undefined,
        phoneNumber: form.phoneNumber.trim() || undefined,
        email: form.email.trim() || undefined,
        chinaManufacturer: form.chinaManufacturer.trim() || undefined,
      }
      await onSubmit(data)
    } catch {
      // handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleChange = (field: keyof SiteFormValues, value: string) => {
    setForm((prev) => ({ ...prev, [field]: value }))
    if (errors[field]) setErrors((prev) => ({ ...prev, [field]: undefined }))
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>{mode === "edit" ? "Edit Site" : "New Site"}</DialogTitle>
          <DialogDescription>
            {mode === "edit" ? "Update site details" : "Add a new site"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Site Name */}
          <div className="space-y-2">
            <Label htmlFor="site-name">Site Name</Label>
            <Input
              id="site-name"
              value={form.siteName}
              onChange={(e) => handleChange("siteName", e.target.value)}
              placeholder="e.g. Holzminden HQ"
            />
          </div>

          {/* Country + City */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label>
                Country <span className="text-destructive">*</span>
              </Label>
              <Popover open={countryOpen} onOpenChange={setCountryOpen}>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    role="combobox"
                    aria-expanded={countryOpen}
                    className={cn(
                      "w-full justify-between font-normal",
                      !form.country && "text-muted-foreground",
                      errors.country && "border-destructive"
                    )}
                  >
                    {countries.find((c) => c.code === form.country)?.name || form.country || "Select country..."}
                    <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-[var(--radix-popover-trigger-width)] p-0" align="start">
                  <Command>
                    <CommandInput placeholder="Search country..." />
                    <CommandList>
                      <CommandEmpty>No country found.</CommandEmpty>
                      <CommandGroup>
                        {countries.map((c) => (
                          <CommandItem
                            key={c.code}
                            value={c.name}
                            onSelect={() => {
                              handleChange("country", c.code)
                              setCountryOpen(false)
                            }}
                          >
                            <Check
                              className={cn(
                                "mr-2 h-4 w-4",
                                form.country === c.code ? "opacity-100" : "opacity-0"
                              )}
                            />
                            {c.name}
                          </CommandItem>
                        ))}
                      </CommandGroup>
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
              {errors.country && (
                <p className="text-xs text-destructive">{errors.country}</p>
              )}
            </div>
            <div className="space-y-2">
              <Label htmlFor="site-city">
                City <span className="text-destructive">*</span>
              </Label>
              <Input
                id="site-city"
                value={form.city}
                onChange={(e) => handleChange("city", e.target.value)}
                placeholder="City"
                className={errors.city ? "border-destructive" : ""}
              />
              {errors.city && (
                <p className="text-xs text-destructive">{errors.city}</p>
              )}
            </div>
          </div>

          {/* Address + Zip */}
          <div className="grid grid-cols-3 gap-4">
            <div className="col-span-2 space-y-2">
              <Label htmlFor="site-address">Address</Label>
              <Input
                id="site-address"
                value={form.address}
                onChange={(e) => handleChange("address", e.target.value)}
                placeholder="Street address"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="site-zip">ZIP Code</Label>
              <Input
                id="site-zip"
                value={form.zipCode}
                onChange={(e) => handleChange("zipCode", e.target.value)}
                placeholder="ZIP"
              />
            </div>
          </div>

          {/* State/Region */}
          <div className="space-y-2">
            <Label htmlFor="site-region">State / Region</Label>
            <Input
              id="site-region"
              value={form.stateRegion}
              onChange={(e) => handleChange("stateRegion", e.target.value)}
              placeholder="State or region"
            />
          </div>

          {/* Phone + Email */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="site-phone">Phone</Label>
              <Input
                id="site-phone"
                value={form.phoneNumber}
                onChange={(e) => handleChange("phoneNumber", e.target.value)}
                placeholder="+1 234 567 890"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="site-email">Email</Label>
              <Input
                id="site-email"
                value={form.email}
                onChange={(e) => handleChange("email", e.target.value)}
                placeholder="site@example.com"
              />
            </div>
          </div>

          {/* China Manufacturer */}
          <div className="space-y-2">
            <Label htmlFor="site-china">China Manufacturer Name</Label>
            <Input
              id="site-china"
              value={form.chinaManufacturer}
              onChange={(e) => handleChange("chinaManufacturer", e.target.value)}
              placeholder="Registered name for China market"
            />
          </div>
        </div>

        <DialogFooter>
          <Button
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving..." : mode === "edit" ? "Update" : "Create"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
