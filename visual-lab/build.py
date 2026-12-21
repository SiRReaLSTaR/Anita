from pathlib import Path
import base64
def source(path):
    return Path(path).read_text()
html = source('ui').replace('</style>',source('radiance.css')+'</style>')+source('radiance.js')+source('tul.js')+source('app.js')+'</script></html>'
Path('index.html').write_text(html)
if __name__ == '__main__' and '--standalone' in __import__('sys').argv:
    uri='data:image/png;base64,'+base64.b64encode(Path('concept.png').read_bytes()).decode()
    Path('ANITA-Live.html').write_text(html.replace('concept.png',uri))
