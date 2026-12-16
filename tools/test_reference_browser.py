"""Real browser checks and screenshots of the documentary reference, not Compose previews."""
from pathlib import Path

def main():
    from playwright.sync_api import sync_playwright
    repo = Path(__file__).resolve().parents[1]
    out = repo / "build/reference-browser"
    out.mkdir(parents=True, exist_ok=True)
    with sync_playwright() as pw:
        browser = pw.chromium.launch(headless=True)
        for name, width, height, theme in (("desktop-light",1440,1080,"light"),
                                             ("desktop-dark",1440,1080,"dark"),
                                             ("mobile-light",390,844,"light")):
            page = browser.new_page(viewport={"width":width,"height":height},color_scheme=theme)
            errors = []
            page.on("pageerror", lambda error: errors.append(str(error)))
            page.goto((repo / "reference/index.html").as_uri())
            assert page.title() == "NOUS — Design System Reference"
            assert page.locator("nav a").count() == 11
            assert page.evaluate("document.documentElement.scrollWidth <= innerWidth")
            assert page.evaluate("Array.from(document.querySelectorAll('a[href^=\"#\"]')).every(a => document.getElementById(a.hash.slice(1)))")
            page.screenshot(path=str(out / (name+".png")))
            page.locator("#search").fill("GlassSlider")
            assert page.locator("#selection").is_visible()
            assert page.locator("#actions").is_hidden()
            assert page.locator("#search-status").inner_text() == "1 resultado"
            page.locator("#search").fill("Selecao")
            assert page.locator("#selection").is_visible()
            page.locator("#search").fill("zz-no-matches")
            assert page.locator("#no-results").is_visible()
            page.locator("nav a[href='#selection']").click()
            assert page.locator("#selection").is_visible()
            assert page.locator("#search").input_value() == ""
            page.locator("#selection").scroll_into_view_if_needed()
            page.screenshot(path=str(out / (name+"-selection.png")))
            assert not errors, errors
            page.close()
        browser.close()

if __name__ == "__main__":
    main()
