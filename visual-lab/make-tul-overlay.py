"""Cut out the existing Tül texture without touching the face or main app asset."""
from PIL import Image, ImageFilter
import numpy as np

w = 627
image = Image.open('concept.png').convert('RGB').crop((0, 0, w, w))
pixels = np.asarray(image).astype(np.float32)/255.0
y, x = np.mgrid[:w, :w].astype(np.float32)

def ease(lo, hi, z):
    t = np.clip((z-lo)/(hi-lo), 0, 1)
    return t*t*(3-2*t)

# Silhouette widths at rows of the original 627px Tül texture.
rows = [0,10,22,42,65,95,138,180,228,282,330,385,430,465,505,555,626]
left = [318,281,258,239,222,207,192,183,169,152,130,98,70,48,30,17,8]
right = [321,357,384,405,423,437,449,458,473,492,513,544,569,588,600,615,624]
l = np.interp(y, rows, left)
r = np.interp(y, rows, right)
edge = np.minimum(x-l,r-x)
core = ease(-1,19,edge)
hair = ease(.105,.56,pixels.max(axis=2))*ease(-44,9,edge)*.92
alpha = np.maximum(core,hair)*ease(0,9,y)*(1-ease(497,607,y))
alpha[:,0:2] = 0
alpha[:,-2:] = 0
cut = image.convert('RGBA')
cut.putalpha(Image.fromarray(np.uint8(alpha*255),'L').filter(ImageFilter.GaussianBlur(.7)))
cut.save('tul-overlay.webp',quality=88,method=6,exact=True)
