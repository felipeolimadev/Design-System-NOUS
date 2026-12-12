(()=>{const html=document.documentElement;let theme;try{theme=localStorage.getItem("nous-reference-theme")}catch(e){}html.dataset.theme=theme==="dark"||theme==="light"?theme:(matchMedia("(prefers-color-scheme: dark)").matches?"dark":"light");const b=document.getElementById("theme");function label(){b.textContent=html.dataset.theme==="dark"?"Tema claro":"Tema escuro";b.setAttribute("aria-pressed",String(html.dataset.theme==="dark"))}function syncPreview(){document.querySelectorAll("iframe[data-preview]").forEach(frame=>{const u=new URL(frame.getAttribute("src"),location.href);if(u.searchParams.get("theme")!==html.dataset.theme){u.searchParams.set("theme",html.dataset.theme);frame.src=u.href}if(frame.id==="destination-preview"){const link=document.getElementById("open-preview");if(link)link.href=u.href}})}label();syncPreview();b.addEventListener("click",()=>{html.dataset.theme=html.dataset.theme==="dark"?"light":"dark";try{localStorage.setItem("nous-reference-theme",html.dataset.theme)}catch(e){}label();syncPreview()});const m=document.getElementById("menu"),n=document.getElementById("navigation"),scrim=document.getElementById("drawer-scrim"),activeRail=document.querySelector("[data-active-rail]");const shell=document.querySelector(".shell"),wide=matchMedia("(min-width:1000px)");let lastTrigger=m;function syncDrawerMode(){const open=n.classList.contains("open");shell.classList.toggle("drawer-open",open);scrim.hidden=!open||wide.matches}function drawer(open,trigger,focus=true){if(open){lastTrigger=trigger||m;n.inert=false;n.classList.add("open");if(focus)n.querySelector("button").focus({preventScroll:true})}else{n.classList.remove("open");if(n.contains(document.activeElement))lastTrigger.focus({preventScroll:true});n.inert=true}syncDrawerMode();m.setAttribute("aria-expanded",String(open));activeRail?.setAttribute("aria-expanded",String(open));try{sessionStorage.setItem("nous-reference-drawer",open?"open":"closed")}catch(e){}}m.addEventListener("click",()=>drawer(!n.classList.contains("open"),m));activeRail?.addEventListener("click",e=>{e.preventDefault();drawer(!n.classList.contains("open"),activeRail)});document.getElementById("drawer-close").addEventListener("click",()=>drawer(false));scrim.addEventListener("click",()=>drawer(false));document.addEventListener("keydown",e=>{if(e.key==="Escape"&&n.classList.contains("open"))drawer(false)});wide.addEventListener("change",syncDrawerMode);const header=document.querySelector("header");function syncHeader(){html.style.setProperty("--header-height",header.getBoundingClientRect().height+"px")}syncHeader();new ResizeObserver(syncHeader).observe(header);let remembered;try{remembered=sessionStorage.getItem("nous-reference-drawer")}catch(e){}if(wide.matches&&activeRail&&(remembered==="open")){drawer(true,activeRail,false);const current=n.querySelector('[aria-current="page"]');if(current&&current.getBoundingClientRect().bottom>n.getBoundingClientRect().bottom)n.scrollTop=current.offsetTop-n.offsetTop-100}const search=document.getElementById("search");
if(search){
 const cards=[...document.querySelectorAll("[data-destination]")], groups=[...document.querySelectorAll("[data-destination-group]")], aux=[...document.querySelectorAll("[data-auxiliary]")];
 const only=document.getElementById("live-only"),availability=document.getElementById("availability-filter"),count=document.getElementById("result-count"),empty=document.getElementById("empty-results");
 const norm=s=>s.normalize("NFD").replace(/[\u0300-\u036f]/g,"").toLowerCase().trim();
 const key="nous-functional-search-v1";
 try{const saved=JSON.parse(sessionStorage.getItem(key)||"null");if(saved){search.value=saved.q||"";only.checked=!!saved.live;availability.value=saved.status||""}}catch(e){}
 const update=()=>{
   const q=norm(search.value),words=q.split(/\s+/).filter(Boolean);
   let matched=0;
   cards.forEach(card=>{
     const valid=words.every(word=>card.dataset.terms.includes(word))&&(!only.checked||card.dataset.live==="1")&&(!availability.value||availability.value===card.dataset.status);
     card.hidden=!valid;
     if(valid)matched++;
     const exact=card.dataset.variants.split("|").find(api=>norm(api)===q);
     const url=new URL(card.href);
     if(exact)url.searchParams.set("variant",exact);else url.searchParams.delete("variant");
     card.href=url.href;
   });
   groups.forEach(group=>group.hidden=!group.querySelector("[data-destination]:not([hidden])"));
   let auxMatches=0;
   aux.forEach(item=>{item.hidden=!!(only.checked||availability.value)||!words.every(w=>norm(item.dataset.auxiliary).includes(w));if(!item.hidden)auxMatches++});
   document.getElementById("auxiliary").hidden=auxMatches===0;
   count.textContent=matched+" destinos encontrados"+(q&&auxMatches?" · "+auxMatches+" APIs auxiliares":"");
   empty.hidden=matched+auxMatches!==0;
   try{sessionStorage.setItem(key,JSON.stringify({q:search.value,live:only.checked,status:availability.value}))}catch(e){}
 };
 search.addEventListener("input",update);only.addEventListener("change",update);availability.addEventListener("change",update);
 document.getElementById("reset-search").addEventListener("click",()=>{search.value="";only.checked=false;availability.value="";update();search.focus()});
 if(location.hash.startsWith("#group-")){search.value="";only.checked=false;availability.value=""}
 update();
}
const variant=document.getElementById("destination-variant"),preview=document.getElementById("destination-preview");
if(variant&&preview){
 const requested=new URLSearchParams(location.search).get("variant");
 if([...variant.options].some(o=>o.value===requested))variant.value=requested;
 function load(){
   const u=new URL(preview.getAttribute("src"),location.href);
   u.searchParams.set("component",variant.value);u.searchParams.set("theme",html.dataset.theme);
   preview.dataset.preview=variant.value;preview.src=u.href;document.getElementById("open-preview").href=u.href;
 }
 variant.addEventListener("change",load);document.getElementById("reset-preview").addEventListener("click",load);load();
}
document.querySelectorAll("[data-copy]").forEach(btn=>btn.addEventListener("click",async()=>{
 const status=document.getElementById("copy-status");
 try{await navigator.clipboard.writeText(document.getElementById(btn.dataset.copy).textContent);status.textContent="Copiado."}catch(e){status.textContent="Não foi possível copiar automaticamente; selecione o código."}
}));
const tabs=[...document.querySelectorAll("[data-doc-tab]")],panels=[...document.querySelectorAll("[data-doc-panel]")];if(tabs.length){function select(){const target=document.getElementById(location.hash.slice(1)),active=target?.closest("[data-doc-panel]")?.dataset.docPanel||"overview";tabs.forEach(t=>t.setAttribute("aria-current",String(t.dataset.docTab===active)));panels.forEach(p=>p.hidden=p.dataset.docPanel!==active);const list=document.getElementById("article-links");list.replaceChildren();document.querySelectorAll("[data-doc-panel]:not([hidden]) h2[id]").forEach(h=>{const a=document.createElement("a");a.href="#"+h.id;a.textContent=h.textContent;list.append(a)})}window.addEventListener("hashchange",select);select()}})();