"""Install test-only mixin into the specified source tree after packaging production JAR."""
from pathlib import Path
import json,re,sys,shutil
q=Path(__file__).parent
d=Path(sys.argv[1]).resolve()
src=d/'src/main/java/rolano/totemcpm'
shutil.copy(q/'SkinQa.java',src/'SkinQa.java')
shutil.copy(q/'SkinQaMixin.java',src/'mixin/SkinQaMixin.java')
p=next((d/'src/main/resources').glob('totem-cpm-compat.mixins.json'))
j=json.loads(p.read_text());j['client'].append('SkinQaMixin');p.write_text(json.dumps(j,indent=2))
# Put the observation directly on the successful renderer path in the test sources.
p=src/'CpmDollRenderer.java';s=p.read_text()
if 'boolean bl10 = true;' in s:
    s=s.replace('boolean bl10 = true;', 'SkinQa.rendered(totemName, dollRenderContext, true);\n            boolean bl10 = true;')
elif 'public static boolean render(PoseStack pose, MultiBufferSource buffers, DollRenderContext type, TotemName name' in s:
    s=s.replace('            return true;\n        } catch (RuntimeException | LinkageError error)', '            SkinQa.rendered(name, type, true);\n            return true;\n        } catch (RuntimeException | LinkageError error)',1)
else:
    s=s.replace('            return true;\n        } catch (RuntimeException | LinkageError error)', '            SkinQa.rendered(name, mode, true);\n            return true;\n        } catch (RuntimeException | LinkageError error)',1)
if 'private static void draw(Preview preview' in s:
    s=s.replace('model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(preview.skin()))', 'SkinQa.legacyPose(seated, model.leftLeg.xRot, model.rightLeg.xRot);\n                model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(preview.skin()))', 1)
elif 'if (doll.definition() == null)' in s and 'model.renderToBuffer(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(doll.skin().texture()))' in s:
    s=s.replace('model.renderToBuffer(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(doll.skin().texture()))', 'SkinQa.legacyPose(seated, model.leftLeg.xRot, model.rightLeg.xRot);\n            model.renderToBuffer(pose, buffers.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(doll.skin().texture()))', 1)
if 'SkinQa.rendered' not in s: raise RuntimeError(f"renderer not instrumented {p}")
p.write_text(s)
for name in ['run','run/client','runs/client']:
    r=d/name;r.mkdir(parents=True,exist_ok=True)
    (r/'options.txt').write_text('onboardAccessibility:false\npauseOnLostFocus:false\nrenderDistance:2\nsimulationDistance:5\nmaxFps:45\nmasterVolume:0.0\n')
