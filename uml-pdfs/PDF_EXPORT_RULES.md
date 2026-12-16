# PDF Export Rules (`uml-pdfs/`)

Follow these rules whenever exporting or refreshing LLD revision PDFs so every PDF matches the exact **Antigravity Canvas** look.

## 1. Always Export From Antigravity Canvas (Never Mermaid `UML.md`)
- **Rule:** Individual pattern PDFs (`01-strategy.pdf` … `16-bridge.pdf`) **MUST** be exported from `<artifactDir>\pXX_<slug>_canvas.md` (which embeds custom dark-theme SVGs), **NOT** from `02-design-patterns\<slug>\UML.md` (which uses Mermaid `classDiagram` with curved arrows).
- **Do NOT auto-run exports:** Agents should print the 1-line command and let the user run it (or run only after explicit sign-off).
- **Windows File-Lock Rule:** Close any open PDF viewer tab (or delete the stale PDF first) before overwriting an existing `.pdf` in `d:\Learning\LLD\uml-pdfs\`.

## 2. SVG Visual Standard (Color-Coded Inner Borders + Role Pills)
- Dark background `#18181b`, class cards `#27272a`, **no outer dashed group frames**, zero line crossings, and zero XML comments (`<!-- ... -->`).
- Use colored inner class borders + compact top role pill badges per layer:
  - **Sky Blue (`#38bdf8`):** Caller / Client / Context / Invoker / Facade
  - **Amber (`#f59e0b`):** Contract / Interface / Standardized DTO
  - **Emerald (`#10b981`):** Concrete Implementations (`Adapter`, `ConcreteState`, `ConcreteCommand`)
  - **Violet (`#a78bfa`):** Wrapped External / Target Receivers / Subsystems (`Adaptee`, `Receiver`, `Subsystem`)

## 3. Exact Export Commands
```powershell
# Export a single Antigravity Canvas to uml-pdfs/<slug>.pdf:
python d:\Learning\LLD\scripts\export_uml_pdf.py "<artifactDir>\pXX_<slug>_canvas.md" --out d:\Learning\LLD\uml-pdfs\<slug>.pdf

# Export all completed Canvases in an artifact directory:
Get-ChildItem "<artifactDir>\p*_canvas.md" | ForEach-Object {
    python d:\Learning\LLD\scripts\export_uml_pdf.py $_.FullName
}
```
