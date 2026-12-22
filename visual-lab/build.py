from pathlib import Path
import base64
def source(path):
    return Path(path).read_text()
html = source('ui').replace('</style>',source('radiance.css')+'</style>')+source('radiance.js')+source('tul.js')+source('app.js')+'</script></html>'
Path('index.html').write_text(html)
# Reuse the production Tül mesh and sentiment rules in the isolated Android overlay.
app = source('app.js')
sentiment = app[app.index('function sentiment('):app.index('function applyAvatarPalette(')]
floating = source('float-ui.html') + source('tul.js') + '\n' + sentiment + source('float-avatar.js') + '</script></html>'
Path('float.html').write_text(floating)

if __name__ == '__main__' and '--standalone' in __import__('sys').argv:
    uri='data:image/png;base64,'+base64.b64encode(Path('concept.png').read_bytes()).decode()
    overlay='data:image/webp;base64,'+base64.b64encode(Path('tul-overlay.webp').read_bytes()).decode()
    Path('ANITA-Live.html').write_text(html.replace('concept.png',uri).replace('tul-overlay.webp',overlay))
