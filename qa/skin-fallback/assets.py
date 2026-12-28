"""Populate only necessary non-audio client assets for QA runs."""
import hashlib, json, os, sys, urllib.request
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
version=sys.argv[1].split("-",1)[1]
def read(url): return urllib.request.urlopen(url,timeout=60).read()
manifest=json.loads(read("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))
v=next(x for x in manifest['versions'] if x['id']==version)
meta=json.loads(read(v['url']));a=meta['assetIndex']
index=read(a['url']);assert hashlib.sha1(index).hexdigest()==a['sha1']
assets=json.loads(index)
# The manifest itself contains no copyrighted music data; fetch only selected UI/font files.
root=Path.home()/'.gradle/caches/mtd-skin-qa-assets';(root/'indexes').mkdir(parents=True,exist_ok=True)
(root/'indexes'/f"{a['id']}.json").write_bytes(index)
entries={x['hash']:x for k,x in assets['objects'].items() if any(z in k for z in ('/font/','/icons/','/lang/en_us','/texts/','/textures/gui/')) and not k.endswith('.ogg')}
def fetch(x):
 h=x['hash'];p=root/'objects'/h[:2]/h
 if p.exists():return
 p.parent.mkdir(parents=True,exist_ok=True)
 data=read(f'https://resources.download.minecraft.net/{h[:2]}/{h}')
 assert hashlib.sha1(data).hexdigest()==h
 p.write_bytes(data)
with ThreadPoolExecutor(max_workers=8) as pool:list(pool.map(fetch,entries.values()))
for name in ['fabric-loom/assets','minecraft/assets','forge_gradle/assets','neoformruntime/assets','neoformruntime/assets-indexes']:
 p=Path.home()/'.gradle/caches'/name
 if not p.exists():p.parent.mkdir(parents=True,exist_ok=True);p.symlink_to(root,target_is_directory=True)
 else:
  # Gradle setup may have created an empty assets directory.
  for q in ['indexes','objects']:
   dest=p/q
   if not dest.exists():dest.symlink_to(root/q,target_is_directory=True)
# ModDevGradle normally writes this file during downloadAssets; supply the
# exact format from its DownloadedAssetsReference with our filtered asset cache.
if sys.argv[1].startswith('neoforge-'):
 p=Path('ports')/sys.argv[1]/'build/moddev/minecraft_assets.properties'
 p.parent.mkdir(parents=True,exist_ok=True)
 p.write_text(f"assets_root={root.as_posix()}\nasset_index={a['id']}\n")
print("QA assets",a['id'],len(entries))
