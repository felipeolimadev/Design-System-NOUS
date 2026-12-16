"use strict";
const search = document.getElementById("search");
const sections = [...document.querySelectorAll("[data-section]")];
const status = document.getElementById("search-status");
const empty = document.getElementById("no-results");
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

// Load the compiled specimen only on request, never on every documentation visit.
const loadTick = document.getElementById("load-tick");
const tickHost = document.getElementById("tick-host");
loadTick.addEventListener("click", () => {
  if (tickHost.hidden) {
    const frame = document.createElement("iframe");
    frame.id = "tick-preview-frame";
    frame.title = "Seleção e trilha de ajuste interativas, Compose WebAssembly";
    frame.src = "previews/tick/index.html";
    tickHost.replaceChildren(frame);
    tickHost.hidden = false;
    loadTick.setAttribute("aria-expanded", "true");
    loadTick.textContent = "Fechar exemplo";
  } else {
    tickHost.replaceChildren();
    tickHost.hidden = true;
    loadTick.setAttribute("aria-expanded", "false");
    loadTick.textContent = "Carregar exemplo nativo";
  }
});

// Independent lazy feedback specimen; never mount the animated loader by default.
const loadFeedback = document.getElementById("load-feedback");
const feedbackHost = document.getElementById("feedback-host");
loadFeedback.addEventListener("click", () => {
  if (feedbackHost.hidden) {
    const frame = document.createElement("iframe");
    frame.id = "feedback-preview-frame";
    frame.title = "GlassLoader e GlassToast interativos, Compose WebAssembly";
    frame.src = "previews/tick/index.html?demo=feedback";
    feedbackHost.replaceChildren(frame);
    feedbackHost.hidden = false;
    loadFeedback.setAttribute("aria-expanded", "true");
    loadFeedback.textContent = "Fechar exemplo";
  } else {
    feedbackHost.replaceChildren();
    feedbackHost.hidden = true;
    loadFeedback.setAttribute("aria-expanded", "false");
    loadFeedback.textContent = "Carregar exemplo nativo";
  }
});

// Independent lazy navigation specimen.
const loadNavigation = document.getElementById("load-navigation");
const navigationHost = document.getElementById("navigation-host");
loadNavigation.addEventListener("click", () => {
  if (navigationHost.hidden) {
    const frame = document.createElement("iframe");
    frame.id = "navigation-preview-frame";
    frame.title = "GlassTabs interativo, Compose WebAssembly";
    frame.src = "previews/tick/index.html?demo=navigation";
    navigationHost.replaceChildren(frame);
    navigationHost.hidden = false;
    loadNavigation.setAttribute("aria-expanded", "true");
    loadNavigation.textContent = "Fechar exemplo";
  } else {
    navigationHost.replaceChildren();
    navigationHost.hidden = true;
    loadNavigation.setAttribute("aria-expanded", "false");
    loadNavigation.textContent = "Carregar exemplo nativo";
  }
});
