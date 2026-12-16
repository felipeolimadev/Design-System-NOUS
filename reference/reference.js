"use strict";
const search = document.getElementById("search");
const sections = [...document.querySelectorAll("[data-section]")];
const status = document.getElementById("search-status");
const empty = document.getElementById("no-results");
const previewDisposers = new Map();
const normalize = text => text.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
search.addEventListener("input", () => {
  const terms = normalize(search.value.trim()).split(/\s+/).filter(Boolean);
  let total = 0;
  for (const section of sections) {
    let count = 0;
    const heading = section.querySelector(".section-head").textContent;
    for (const entry of section.querySelectorAll("[data-entry]")) {
      const haystack = normalize(heading + " " + entry.textContent);
      const show = terms.every(term => haystack.includes(term));
      if (!show) previewDisposers.get(entry)?.();
      entry.hidden = !show;
      if (show) count++;
    }
    section.hidden = count === 0;
    total += count;
  }
  status.textContent = terms.length ? total + (total === 1 ? " resultado" : " resultados") : "";
  empty.hidden = total !== 0;
});
document.querySelectorAll("nav a").forEach(link => link.addEventListener("click", () => {
  if (search.value) {
    search.value = "";
    search.dispatchEvent(new Event("input"));
  }
  document.querySelectorAll("nav a").forEach(other => other.removeAttribute("aria-current"));
  link.setAttribute("aria-current", "location");
}));

// One lifecycle for all independently loaded native specimens. Filtering
// an entry disposes its browsing context, not just its visual container.
function registerPreview({buttonId, hostId, frameId, title, src}) {
  const button = document.getElementById(buttonId);
  const host = document.getElementById(hostId);
  const entry = host.closest("[data-entry]");
  const close = () => {
    if (host.hidden) return;
    host.replaceChildren();
    host.hidden = true;
    button.setAttribute("aria-expanded", "false");
    button.textContent = "Carregar exemplo nativo";
  };
  previewDisposers.set(entry, close);
  button.addEventListener("click", () => {
    if (!host.hidden) {
      close();
      return;
    }
    const frame = document.createElement("iframe");
    frame.id = frameId;
    frame.title = title;
    frame.src = src;
    host.replaceChildren(frame);
    host.hidden = false;
    button.setAttribute("aria-expanded", "true");
    button.textContent = "Fechar exemplo";
  });
}

registerPreview({
  buttonId: "load-tick", hostId: "tick-host", frameId: "tick-preview-frame",
  title: "Seleção e trilha de ajuste interativas, Compose WebAssembly",
  src: "previews/tick/index.html"
});
registerPreview({
  buttonId: "load-feedback", hostId: "feedback-host", frameId: "feedback-preview-frame",
  title: "GlassLoader e GlassToast interativos, Compose WebAssembly",
  src: "previews/tick/index.html?demo=feedback"
});
registerPreview({
  buttonId: "load-navigation", hostId: "navigation-host", frameId: "navigation-preview-frame",
  title: "GlassTabs interativo, Compose WebAssembly",
  src: "previews/tick/index.html?demo=navigation"
});

registerPreview({
  buttonId: "load-actions", hostId: "actions-host", frameId: "actions-preview-frame",
  title: "GlassTextAction interativo, Compose WebAssembly",
  src: "previews/tick/index.html?demo=actions"
});
