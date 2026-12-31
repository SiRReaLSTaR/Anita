# ANITA · Karargâh modu

Mustafa approved a separate cinematic command center inspired by a floating-glass cockpit: the existing ANITA identity in the center, functional device, tasks, calendar, research, memory and project panels. Retain the existing floating avatar, settings, main chat, local commands and external Google Maps; do not reintroduce multiple agents or replace the main screen.

**Approaches:** Replacing the home UI risks previously accepted behavior; a remote web dashboard exposes local information and needs connectivity. Use an isolated native Android Activity hosting bundled offline HTML and original ANITA avatar assets with fixed native actions; open by touch or exact Turkish voice command. Existing floating Live remains managed by its current service. Main chat follows its existing stop-on-leave behavior.

Visual: platinum/ice-blue glass on charcoal, warm accent, subtle orbit and room perspective, responsive tablet landscape and phone portrait. All screens must use readable Turkish labels and actual state; absent permissions/read failures show neutral unavailable status, never invented data.

Data: native battery, brightness, media volume, available storage, pending reminders, calendar permission/count, memory count, Gemini setup, actual floating service phase, installed version and fixed embedded commit. Only explicit clicks reveal private details locally or initiate an existing public-source Gemini review, which uses existing quota. No network WebView, no new credentials or permissions, no automatic modifications/agent actions. Explicit back/close returns to prior screen. Preserve release package/certificate. Include tested .65 Gemini JSON schema patch in next candidate.
