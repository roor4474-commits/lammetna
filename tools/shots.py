"""Walks the installed app on an emulator and saves a picture of each screen."""
import os, re, subprocess, time, xml.etree.ElementTree as ET
from PIL import Image

os.makedirs('shots', exist_ok=True)
log, taken = [], []

def adb(*a):
    return subprocess.run(['adb', *a], capture_output=True).stdout

def find(text, mode='in'):
    adb('shell', 'uiautomator', 'dump', '/sdcard/u.xml')
    try:
        root = ET.fromstring(adb('exec-out', 'cat', '/sdcard/u.xml'))
    except ET.ParseError:
        return None
    bar = any('بطل اللمة' in n.get('text', '') for n in root.iter('node'))
    for n in root.iter('node'):
        t = n.get('text', '').strip()
        if (t == text if mode == 'exact' else t.endswith(text) if mode == 'end' else text in t):
            x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
            limit = 1960 if bar else 2200
            if y2 - y1 > 8 and (y1 + y2) // 2 < limit:
                return (x1 + x2) // 2, (y1 + y2) // 2

def press(at, wait=.8):
    adb('shell', 'input', 'tap', str(at[0]), str(at[1]))
    time.sleep(wait)

def seek(text, mode='in'):
    """like find, but looks down and then back up the page first"""
    for swipe in (None, ('1700', '700'), ('1700', '700'), ('600', '2000')):
        if swipe:
            adb('shell', 'input', 'swipe', '500', swipe[0], '500', swipe[1], '300'); time.sleep(.8)
        at = find(text, mode)
        if at:
            return at

def tap(text, wait=1.5):
    for attempt in range(6):
        at = find(text)
        if at:
            adb('shell', 'input', 'tap', str(at[0]), str(at[1]))
            time.sleep(wait)
            return True
        if attempt in (1, 2):
            adb('shell', 'input', 'swipe', '500', '1700', '500', '700', '300')
        elif attempt in (3, 4):
            adb('shell', 'input', 'swipe', '500', '600', '500', '2000', '200')
        time.sleep(1)
    log.append('not found: ' + text)
    return False

def shot(name):
    path = f'shots/{name}.png'
    open(path, 'wb').write(adb('exec-out', 'screencap', '-p'))
    taken.append(path)

def start():
    adb('shell', 'am', 'force-stop', 'com.lammetna.app')
    adb('shell', 'am', 'start', '-n', 'com.lammetna.app/.MainActivity')
    time.sleep(6)

def home():
    start()
    tap('يلا نبلش', 2)


def hold(name, wait=2.5):
    shot(name + '-covered')
    adb('shell', 'input', 'swipe', '540', '1050', '540', '1050', '1100'); time.sleep(wait)
    shot(name + '-open')

start()
tap('يلا نبلش'); tap('تخطي')
tap('اكتب اسم اللاعب')
for name in ('Ali', 'Sara', 'Omar', 'Noor', 'Zaid'):
    adb('shell', 'input', 'text', name); adb('shell', 'input', 'keyevent', '66'); time.sleep(.7)
adb('shell', 'input', 'keyevent', '111'); time.sleep(1)

home(); tap('المافيا'); tap('وزّع')
for i in range(5):
    tap('اعرض'); hold('mafia%d' % i); tap('حفظت')

# one night and one vote, to reach the verdict card
for step in range(40):
    if find('منو طردتوا'): break
    for label, mode in (('اعرض', 'in'), ('تم، اخفي', 'in'), ('كمّلوا', 'in'), ('ابدأ', 'exact')):
        at = find(label, mode)
        if at: press(at, 2.5); break
    else:
        if find('منو تفحص'): shot('night-detective')
        for name in ('Ali', 'Sara', 'Omar', 'Noor', 'Zaid'):
            at = find(name, 'exact')
            if at: press(at, 1.5); break
for name in ('Ali', 'Sara', 'Omar', 'Noor'):
    at = seek(name, 'exact')
    if at:
        press(at); tap('إي'); break
shot('vote-before'); tap('اكشف', 2); shot('vote-shuffling'); time.sleep(9); shot('vote-landed')

home(); tap('برة السالفة'); tap('عشوائي')
tap('اعرض'); hold('out')

home(); tap('وجه لوجه'); tap('يلا', 3); tap('من لاعبين التطبيق')
tap('اعرض'); shot('duel-card'); tap('حفظته'); tap('اعرض'); tap('حفظته')
for point in range(6):
    if not seek('أريد أخمّن'): break
    tap('أريد أخمّن'); tap('گلته'); tap('اكشف', 11)
    if point == 0: shot('duel-verdict')
    tap('كمّل'); tap('خمّنه صح')
    if seek('منو الفايز') or find('اكشف'): break
    tap('الجولة الجاية')
    for i in range(2):
        tap('اعرض'); tap('حفظته')
tap('اكشف', 11); shot('winner-verdict'); tap('كمّل', 4); shot('champion')

for i in range(0, len(taken), 8):
    images = [Image.open(p).convert('RGB').resize((360, 780)) for p in taken[i:i + 8]]
    sheet = Image.new('RGB', (1440, 1560), 'gray')
    for k, im in enumerate(images):
        sheet.paste(im, ((k % 4) * 360, (k // 4) * 780))
    sheet.save(f'shots/sheet{i // 8 + 1}.jpg', quality=82)
open('shots/log.txt', 'w').write('\n'.join(log) + '\n')
