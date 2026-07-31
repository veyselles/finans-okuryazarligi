from pathlib import Path
p = Path('c:/Users/emin/OneDrive/Desktop/foyy/foyy-frontend/src/api/client.ts')
text = p.read_text(encoding='utf-8')
text = text.replace('      config.headers["Authorization"] = `******;', '      config.headers["Authorization"] = `Bearer ${parsed.token}`;')
p.write_text(text, encoding='utf-8')
