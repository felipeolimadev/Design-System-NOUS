"""Evidence-based NOUS readiness; WebAssembly coverage is intentionally independent."""
import hashlib, json, re
from pathlib import Path
from validate_figma_catalogue import validate, MANIFEST, RENDERER

ROOT = Path(__file__).resolve().parents[1]
PATH = ROOT / "reference/maturity.json"
BASE = "https://github.com/felipeolimadev/Design-System-NOUS"
DIMENSIONS = {
    "identity": ("Identidade visual", [
        ("tokens", "Mapeamento de tokens e papéis NOUS revisado", "Auditar cores, tipografia, geometria, densidade e hierarquia contra DESIGN e P0."),
        ("originality", "Identidade Organic Spatial aprovada", "Comparar com a direção NOUS aprovada; obter revisão visual sem aparência genérica.")]),
    "fidelity": ("Fidelidade ao design", [
        ("masters", "Referências Figma mapeadas", "Verificar manifesto e vínculo com os mestres."),
        ("parity", "Geometria e aparência comparadas com Figma", "Comparar capturas atuais claro/escuro, dimensões e estados com os mestres; registrar diferenças.")]),
    "implementation": ("Implementação e estados", [
        ("api", "API Kotlin e exemplo canônico presentes", "Validar API e despacho do catálogo Android."),
        ("states", "Variantes, estados e callbacks verificados", "Executar todas as variantes aplicáveis, testar callbacks, disabled/error/loading e compatibilidade.")]),
    "materials": ("Materiais e óptica", [
        ("material_roles", "Material, camadas e contraste adequados", "Auditar material por função, acabamento, profundidade e contraste."),
        ("fallback", "Política de material e fallbacks verificados", "Testar fundo, transparência reduzida, ausência de host e plataformas aplicáveis; justificar N/A quando cabível.")]),
    "interaction": ("Interação e movimento", [
        ("behavior", "Interação, gestos e foco funcional", "Verificar interação real, navegação, toque, teclado e callbacks aplicáveis."),
        ("motion", "Movimento, redução e feedback revisados", "Verificar continuidade, animações, reduced motion e haptics quando aplicáveis.")]),
    "adaptive": ("Adaptabilidade", [
        ("themes", "Temas claro/escuro revisados na versão atual", "Inspecionar capturas de ambos os temas no SHA atual."),
        ("layouts", "Layout adaptativo e texto ampliado verificados", "Testar larguras, landscape, RTL, insets e escala tipográfica 200%.")]),
    "accessibility": ("Acessibilidade", [
        ("contrast", "Contraste e alvos de toque verificados", "Medir contraste e verificar alvos de 48 dp quando interativos."),
        ("semantics", "Semântica, TalkBack e teclado verificados", "Validar descrições, foco, ordem, estados e ações com tecnologias assistivas.")]),
    "performance": ("Desempenho", [
        ("stability", "Build, lint e testes relevantes aprovados", "Vincular resultados da CI no SHA testado e verificar regressões."),
        ("pacing", "Desempenho e estabilidade em dispositivo", "Medir frame pacing e custo da renderização no hardware apropriado.")]),
    "validation": ("Validação e aceite", [
        ("device", "Matriz Android e dispositivo físico verificados", "Executar API 29/31/35 e validação física quando exigida."),
        ("owner", "Aceite explícito e evidências finais", "Apresentar capturas reais, obter aprovação visual explícita e registrar aceite.")]),
}
STATUSES = {"verified", "partial", "pending", "blocked", "not_applicable"}
def digest():
    files = sorted((ROOT/"designsystem/src/main/java").rglob("*.kt"))
    files += sorted((ROOT/"designsystem/src/main/res").rglob("*"))
    files += sorted((ROOT/"spatial-sample/src/main/java").rglob("*.kt"))
    files += [MANIFEST, ROOT/"designsystem/build.gradle.kts", ROOT/"gradle/libs.versions.toml"]
    h=hashlib.sha256()
    for p in files:
        if p.is_file():
            h.update(str(p.relative_to(ROOT)).encode()+b"\0"+p.read_bytes()+b"\0")
    return h.hexdigest()
def definitions():
    return {cid: (dimension,label,next_step) for dimension,(_,checks) in DIMENSIONS.items() for cid,label,next_step in checks}
def read_records(inventory):
    data=json.loads(PATH.read_text())
    if data["schema"]!=1 or set(data["components"])!=set(inventory):
        raise ValueError("Maturity records must match canonical catalogue")
    defs=definitions()
    fingerprint=digest()
    for name,record in data["components"].items():
        if set(record["criteria"])!=set(defs):
            raise ValueError(f"{name}: incomplete checklist")
        for cid,item in record["criteria"].items():
            if item["status"] not in STATUSES or not item.get("next"):
                raise ValueError(f"{name}: invalid {cid}")
            if item["status"] in ("verified","not_applicable"):
                if not item.get("evidence") or not re.fullmatch(r"[0-9a-f]{40}",item.get("sha","")):
                    raise ValueError(f"{name}: missing evidence for {cid}")
                if item["status"]=="not_applicable" and not item.get("reason"):
                    raise ValueError(f"{name}: unjustified exclusion")
                # Conservative shared-source invalidation: no stale credit after Android changes.
                if item.get("fingerprint") != fingerprint:
                    item["status"]="pending"
                    item["next"]="Revalidar após alteração nas fontes compartilhadas. "+item["next"]
    return data
def summarize(record):
    checks=record["criteria"]
    applicable=[v for v in checks.values() if v["status"]!="not_applicable"]
    verified=sum(v["status"]=="verified" for v in applicable)
    return {"percent":round(100*verified/len(applicable)) if applicable else None,
            "verified":verified,"applicable":len(applicable)}
def bootstrap(inventory,sources,sha):
    validate(MANIFEST.read_text(),RENDERER.read_text())
    fp=digest()
    evidence=json.loads((ROOT/"reference/evidence/index.json").read_text())
    result={"schema":1,"method":"v1: verified applicable checks / applicable checks; equal weight, no partial credit","baseline_sha":sha,"components":{}}
    for name,rows in inventory.items():
        axes=sorted({part for _,_,raw in rows for part in raw.split(", ") if not part.startswith("Theme=")})
        history=[{"file":file,"sha":e["sha"],"run":e["run"],"theme":e["theme"],"state":e["state"]} for file,e in evidence.items() if e["component"]==name]
        checks={cid:{"status":"pending","next":step} for cid,(_,_,step) in definitions().items()}
        for cid,link in [
            ("api",BASE+"/blob/"+sha+"/"+sources[name][0][0]+"#L"+str(sources[name][0][1])),
            ("masters",BASE+"/blob/"+sha+"/"+str(MANIFEST.relative_to(ROOT)))]:
            checks[cid]={"status":"verified","next":"Manter e revalidar quando a fonte mudar.","sha":sha,"fingerprint":fp,"evidence":[link,BASE+"/blob/"+sha+"/"+str(RENDERER.relative_to(ROOT))]}
        checks["states"]["next"]+=" Referências registradas: "+("; ".join(axes) or "estado padrão")+"."
        if history:
            checks["themes"]["status"]="partial"
            checks["themes"]["next"]="Há capturas históricas arquivadas; comparar com o SHA atual e revisar todos os estados aplicáveis."
        result["components"][name]={"family":rows[0][0],"review_sha":sha,"review_date":"2026-12-11","criteria":checks,"historical_captures":history}
    return result
if __name__=="__main__":
    import subprocess
    from build_reference import load_inventory,source_index
    assert not PATH.exists(), "Never overwrite an existing audit"
    inventory=load_inventory()
    sha=subprocess.check_output(["git","rev-parse","HEAD"],text=True).strip()
    PATH.write_text(json.dumps(bootstrap(inventory,source_index(inventory),sha),ensure_ascii=False,indent=2)+"\n")
