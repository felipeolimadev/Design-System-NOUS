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
