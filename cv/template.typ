// Minimal single-column A4 engineering CV template.

#let ink = rgb("#1A1D21")
#let body-ink = rgb("#2A2F35")
#let meta-ink = rgb("#3A4149")
#let muted = rgb("#525A63")
#let link-ink = rgb("#355064")
#let bullet-color = rgb("#8C959F")
#let rule-color = rgb("#DCE1E6")

// Muted print-safe semantic icon colors
#let col-star = rgb("#B57600")
#let col-dl = rgb("#2A6F4E")
#let col-pr = rgb("#6B46A1")
#let col-award = rgb("#A86418")

#let live(key, fallback) = int(sys.inputs.at(key, default: str(fallback)))

#let thousands(n) = {
  let s = str(n)
  if s.len() <= 3 { s } else { s.slice(0, s.len() - 3) + "," + s.slice(s.len() - 3) }
}

#let compact(n) = if n >= 1000 { str(calc.floor(n / 100) / 10) + "k" } else { str(n) }

#let svg-icon(path, color: muted, size: 9pt, baseline: 1.5pt) = box(
  baseline: baseline,
  image(
    bytes(read("/cv/icons/" + path).replace("currentColor", color.to-hex())),
    format: "svg",
    width: size,
  ),
)

#let phone-icon(color: muted, size: 9pt, baseline: 1.5pt) = box(
  baseline: baseline,
  image(
    bytes(
      "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16' fill='" + color.to-hex() + "'><path d='M3.654 1.328a.678.678 0 0 0-1.015-.063L1.605 2.3c-.483.484-.661 1.169-.45 1.77a17.6 17.6 0 0 0 4.168 6.608 17.6 17.6 0 0 0 6.608 4.168c.601.211 1.286.033 1.77-.45l1.034-1.034a.678.678 0 0 0-.063-1.015l-2.307-1.794a.68.68 0 0 0-.58-.122l-2.19.547a1.75 1.75 0 0 1-1.657-.459L5.482 8.062a1.75 1.75 0 0 1-.46-1.657l.548-2.19a.68.68 0 0 0-.122-.58z'/></svg>"
    ),
    format: "svg",
    width: size,
  ),
)

#let contact-link(icon-path, dest, label) = link(dest)[#box[#svg-icon(icon-path, color: muted, size: 8.8pt, baseline: 1.5pt)#h(3.5pt)#text(fill: body-ink, weight: "regular", label)]]

#let contact-phone(label) = box[#phone-icon(color: muted, size: 8.5pt, baseline: 1.4pt)#h(3.5pt)#text(fill: body-ink, weight: "regular", label)]

#let dl-icon(color: col-dl, size: 8.4pt, baseline: 1.4pt) = box(
  baseline: baseline,
  image(
    bytes(
      "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 16 16' fill='" + color.to-hex() + "'><path d='M2.75 14A1.75 1.75 0 0 1 1 12.25v-2.5a.75.75 0 0 1 1.5 0v2.5c0 .138.112.25.25.25h10.5a.25.25 0 0 0 .25-.25v-2.5a.75.75 0 0 1 1.5 0v2.5A1.75 1.75 0 0 1 13.25 14Z'/><path d='M7.25 7.689V2a.75.75 0 0 1 1.5 0v5.689l1.97-1.969a.749.749 0 1 1 1.06 1.06l-3.25 3.25a.749.749 0 0 1-1.06 0L4.22 6.78a.749.749 0 1 1 1.06-1.06l1.97 1.969Z'/></svg>"
    ),
    format: "svg",
    width: size,
  ),
)

#let stat-star(label) = box[#svg-icon("octicons/star-16.svg", color: col-star, size: 8.4pt, baseline: 1.3pt)#h(2.5pt)#text(fill: meta-ink, weight: "medium", label)]
#let stat-dl(label) = box[#dl-icon(color: col-dl, size: 8.2pt, baseline: 1.3pt)#h(2.5pt)#text(fill: meta-ink, weight: "medium", label)]
#let stat-pr(label) = box[#svg-icon("octicons/git-merge-16.svg", color: col-pr, size: 8.4pt, baseline: 1.4pt)#h(2.5pt)#text(fill: meta-ink, weight: "medium", label)]
#let stat-issue(label) = box[#svg-icon("octicons/issue-closed-16.svg", color: col-dl, size: 8.2pt, baseline: 1.3pt)#h(2.5pt)#text(fill: meta-ink, weight: "medium", label)]
#let stat-award(label) = box[#svg-icon("octicons/trophy-16.svg", color: col-award, size: 8.4pt, baseline: 1.3pt)#h(2.5pt)#text(fill: meta-ink, weight: "medium", label)]
#let meta-row(..items) = items.pos().join(h(9pt))

#let ext-link(dest, label) = link(dest)[#text(fill: link-ink, weight: "medium", label)]

#let title-link(dest, label) = link(dest)[#text(fill: ink, weight: "bold", label)#h(2pt)#svg-icon(
  "octicons/arrow-up-right-16.svg",
  color: bullet-color,
  size: 6.8pt,
  baseline: -0.2pt,
)]

#let cv-doc(
  name: "",
  name-sub: none,
  contacts: (),
  lang: "zh",
  font-size: 9.5pt,
  photo: "",
  body,
) = {
  set document(title: name, author: name)
  set page(
    paper: "a4",
    margin: (top: 15.5mm, bottom: 14.5mm, left: 19mm, right: 19mm),
    fill: white,
  )
  set text(
    font: ("Noto Sans SC", "Noto Sans CJK SC", "HarmonyOS Sans SC", "Segoe UI"),
    size: font-size,
    fill: body-ink,
    lang: lang,
  )
  set par(leading: 0.82em, spacing: 0.68em, justify: false)
  set list(
    marker: box(baseline: -2pt, rect(width: 2.5pt, height: 2.5pt, radius: 0.6pt, fill: bullet-color)),
    indent: 0pt,
    body-indent: 6.5pt,
    spacing: 0.62em,
  )
  show link: set text(fill: link-ink)

  // Header
  let header-left = [
    #text(size: 20pt, weight: "bold", fill: ink, tracking: -0.01em, name)
    #if name-sub != none [
      #h(7pt)#text(size: 11.5pt, weight: "regular", fill: muted, name-sub)
    ]
    #v(6.5pt)
    #set text(size: 8.9pt, fill: body-ink)
    #contacts.join(h(11pt))
  ]

  if photo != "" {
    grid(
      columns: (1fr, auto),
      column-gutter: 12pt,
      align: (left + bottom, right + bottom),
      header-left,
      box(radius: 3pt, clip: true, image(photo, width: 22mm)),
    )
  } else {
    header-left
  }

  v(8pt)
  line(length: 100%, stroke: 0.9pt + ink)
  v(3pt)

  body
}

#let cv-section(title) = block(
  above: 14pt,
  below: 6.5pt,
  breakable: false,
  stack(
    dir: ttb,
    spacing: 4pt,
    text(size: 10.5pt, weight: "bold", fill: ink, tracking: 0.04em, title),
    line(length: 100%, stroke: 0.6pt + rule-color),
  ),
)

#let cv-entry(
  title,
  subtitle: none,
  date: none,
  meta: none,
  above: 11pt,
  below: 4.5pt,
) = block(above: above, below: below, breakable: false)[
  #grid(
    columns: (1fr, auto),
    column-gutter: 8pt,
    align: (left + bottom, right + bottom),
    [
      #text(size: 10.1pt, weight: "bold", fill: ink, title)
      #if subtitle != none [
        #h(6pt)#text(size: 9.2pt, weight: "regular", fill: muted, subtitle)
      ]
    ],
    if date != none {
      text(size: 8.8pt, weight: "medium", fill: muted, date)
    },
  )
  #if meta != none [
    #v(2.8pt)
    #text(size: 8.9pt, fill: meta-ink, meta)
  ]
]
