#!/usr/bin/env python3
"""Generate Compose, PNG, ICO and ICNS icons from Mewsy's traced SVG (JDK required)."""
from pathlib import Path
import re
import shutil
import struct
import subprocess
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parent.parent
assets = root / 'desktop/assets'
build = root / 'desktop/build/icon-generation'
build.mkdir(parents=True, exist_ok=True)
svg = ET.parse(assets / 'mewsy-mark.svg').getroot()
paths = svg.findall('{*}path')
arity = {'M': 2, 'L': 2, 'C': 6, 'Q': 4, 'Z': 0}
kmethods = {'M': 'moveTo', 'L': 'lineTo', 'C': 'curveTo', 'Q': 'quadTo', 'Z': 'close'}
jmethods = {'M': 'moveTo', 'L': 'lineTo', 'C': 'curveTo', 'Q': 'quadTo', 'Z': 'closePath'}
kotlin = []
java = []

def kcolor(value):
    return 'Color(0xFF' + value.lstrip('#').upper() + ')'

for index, path in enumerate(paths):
    fill = path.get('fill', 'none')
    stroke = path.get('stroke')
    if fill.startswith('url'):
        brush = 'Brush.linearGradient(listOf(Color(0xFF211247), Color(0xFF160D32)), Offset.Zero, Offset(128f, 128f))'
        jpaint = 'new GradientPaint(0f, 0f, new Color(0x211247), 128f, 128f, new Color(0x160D32))'
    elif fill != 'none':
        brush = 'SolidColor(' + kcolor(fill) + ')'
        jpaint = 'new Color(0x' + fill[1:] + ')'
    else:
        brush = 'null'
        jpaint = 'new Color(0x' + stroke[1:] + ')'
    options = 'fill = ' + brush
    if stroke:
        options += ', stroke = SolidColor(' + kcolor(stroke) + '), strokeLineWidth = ' + path.get('stroke-width') + 'f, strokeLineCap = StrokeCap.Round'
    kotlin.append('        path(' + options + ') {')
    java.append('        Path2D.Double p%d = new Path2D.Double();' % index)
    tokens = re.findall(r'[MLCQZ]|-?\d+(?:\.\d+)?', path.get('d'))
    pos = 0
    while pos < len(tokens):
        op = tokens[pos]
        pos += 1
        count = arity[op]
        values = tokens[pos:pos + count]
        pos += count
        kotlin.append('            ' + kmethods[op] + '(' + ', '.join(v + 'f' for v in values) + ')')
        java.append('        p%d.%s(%s);' % (index, jmethods[op], ', '.join(values)))
    kotlin.append('        }')
    java.append('        g.setPaint(' + jpaint + ');')
    if stroke:
        java.append('        g.setStroke(new BasicStroke(%sf, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));' % path.get('stroke-width'))
        java.append('        g.draw(p%d);' % index)
    else:
        java.append('        g.fill(p%d);' % index)

brand = root / 'shared/src/commonMain/kotlin/com/mochyy/mochymusic/shared/ui/MewsyBrand.kt'
source = brand.read_text()
for imp in ['androidx.compose.ui.geometry.Offset', 'androidx.compose.ui.graphics.Brush', 'androidx.compose.ui.graphics.StrokeCap']:
    if 'import ' + imp + '\n' not in source:
        source = source.replace('import androidx.compose.ui.graphics.Color', 'import ' + imp + '\nimport androidx.compose.ui.graphics.Color', 1)
start = source.index('val MewsyMark: ImageVector by lazy {')
end = source.index('\n@Composable', start)
source = source[:start] + '''val MewsyMark: ImageVector by lazy {
    // Traced from the user-provided reference. Source: desktop/assets/mewsy-mark.svg.
    ImageVector.Builder("Mewsy", 48.dp, 48.dp, 128f, 128f).apply {
''' + '\n'.join(kotlin) + '\n    }.build()\n}\n' + source[end:]
brand.write_text(source)

renderer = '''import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
class RenderMewsyIcon {
    static void draw(Graphics2D g) {
DRAW
    }
    public static void main(String[] args) throws Exception {
        File target = new File(args[0]);
        target.mkdirs();
        for (int size : new int[]{16, 24, 32, 48, 64, 128, 256, 512, 1024}) {
            int renderSize = size * (size <= 256 ? 4 : 2);
            BufferedImage master = new BufferedImage(renderSize, renderSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = master.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.scale(renderSize / 128.0, renderSize / 128.0);
            draw(g);
            g.dispose();
            BufferedImage output = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            g = output.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.drawImage(master, 0, 0, size, size, null);
            g.dispose();
            ImageIO.write(output, "png", new File(target, "mewsy-" + size + ".png"));
        }
    }
}
'''.replace('DRAW', '\n'.join(java))
java_file = build / 'RenderMewsyIcon.java'
java_file.write_text(renderer)
subprocess.run(['java', '-Djava.awt.headless=true', str(java_file), str(build)], check=True)
shutil.copyfile(build / 'mewsy-1024.png', assets / 'mewsy-icon.png')
resources = root / 'desktop/src/main/resources'
resources.mkdir(parents=True, exist_ok=True)
shutil.copyfile(assets / 'mewsy-icon.png', resources / 'mewsy-icon.png')
sizes = [16, 24, 32, 48, 64, 128, 256]
blobs = [(build / ('mewsy-%d.png' % size)).read_bytes() for size in sizes]
header = struct.pack('<HHH', 0, 1, len(blobs))
offset = 6 + 16 * len(blobs)
entries = []
for size, blob in zip(sizes, blobs):
    entries.append(struct.pack('<BBBBHHII', size % 256, size % 256, 0, 0, 1, 32, len(blob), offset))
    offset += len(blob)
(assets / 'mewsy-icon.ico').write_bytes(header + b''.join(entries) + b''.join(blobs))
# PNG-backed ICNS representations work on supported macOS versions without an icon editor.
icns_types = [(16, b'icp4'), (32, b'icp5'), (64, b'icp6'), (128, b'ic07'), (256, b'ic08'), (512, b'ic09'), (1024, b'ic10')]
chunks = []
for size, kind in icns_types:
    blob = (build / ('mewsy-%d.png' % size)).read_bytes()
    chunks.append(kind + struct.pack('>I', len(blob) + 8) + blob)
payload = b''.join(chunks)
(assets / 'mewsy-icon.icns').write_bytes(b'icns' + struct.pack('>I', len(payload) + 8) + payload)
print('Generated Mewsy vector, PNG, Windows ICO and macOS ICNS icons.')
