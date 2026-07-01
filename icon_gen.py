# Сгенерировать иконку для мода
# Запустите: python icon_gen.py
from PIL import Image, ImageDraw, ImageFont

size = 128
img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
draw = ImageDraw.Draw(img)

# Градиентный фон
for y in range(size):
    r = int(40 + (y / size) * 80)
    g = int(60 + (y / size) * 120)
    b = int(100 + (y / size) * 155)
    draw.line([(0, y), (size, y)], fill=(r, g, b, 255))

# Глаз в центре
center = size // 2
draw.ellipse([center-30, center-25, center+30, center+25], fill=(255, 255, 255, 200))
draw.ellipse([center-15, center-12, center+15, center+12], fill=(0, 150, 255, 255))
draw.ellipse([center-5, center-4, center+5, center+4], fill=(255, 255, 255, 255))

img.save('src/main/resources/assets/eternalvisual/icon.png')
print('Icon saved!')
