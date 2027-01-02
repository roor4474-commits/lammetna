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

start()
shot('01-start')
tap('الإعدادات'); shot('02-settings'); tap('أخضر')
start()
tap('يلا نبلش'); tap('تخطي')
tap('اكتب اسم اللاعب')
for name in ('Ali', 'Sara', 'Omar', 'Noor', 'Zaid'):
    adb('shell', 'input', 'text', name); adb('shell', 'input', 'keyevent', '66'); time.sleep(.7)
adb('shell', 'input', 'keyevent', '111'); time.sleep(1)
shot('03-players')
home(); shot('04-home')
adb('shell', 'input', 'swipe', '500', '1700', '500', '500', '400'); time.sleep(1); shot('05-home-more')

home(); tap('تحدي 30'); tap('يلا', 3); shot('06-versus')
tap('اختاروا الأقسام'); tap('اختار الكل'); shot('07-sections')
tap('يلا نبدي'); shot('08-round-intro'); tap('يلا'); shot('09-what-you-know')
tap('سترايك'); tap('باص'); shot('10-strike')
for i in range(3): tap('سترايك', .8)
for i in range(3): tap('سترايك', .8)
shot('11-taken')
def top():
    adb('shell', 'input', 'swipe', '500', '600', '500', '2000', '150'); time.sleep(.8)

# finish round one: "يلا" first, the result card also says "سترايكات"
for step in range(40):
    if find('+1'): break
    at = find('يلا', 'exact') or find('سترايك', 'end') or seek('يلا', 'exact')
    if at: press(at)
    else: top()
tap('+1'); shot('12-auction'); tap('اشتغل'); shot('13-ready'); tap('ابدأ الوقت'); shot('14-counting')
time.sleep(32); shot('15-time-up')
for step in range(30):
    if find('وضع الجرس'): break
    at = seek('يلا', 'exact')
    if at: press(at)
    elif find('ابدأ الوقت'): press(find('ابدأ الوقت'), 33)
    else:
        at = seek('اشتغل') or seek('+1')
        if at: press(at)
        else: top()
shot('16-bell'); tap('وضع الجرس'); shot('17-buzzer')
press((540, 1700), 1.5); shot('18-judge')
tap('✅ صح')
for step in range(40):
    if find('المعلومة'): break
    at = seek('محد عرف') or seek('يلا', 'exact')
    if at: press(at)
    else: top()
shot('19-riddle')
for step in range(5):
    at = seek('محد عرف')
    if not at: break
    press(at, 2)
shot('20-champion')
home(); tap('وجه لوجه'); tap('يلا', 3); shot('21-duel')

# two contact sheets are enough to review everything
for i in range(0, len(taken), 8):
    images = [Image.open(p).convert('RGB').resize((360, 780)) for p in taken[i:i + 8]]
    sheet = Image.new('RGB', (1440, 1560), 'gray')
    for k, im in enumerate(images):
        sheet.paste(im, ((k % 4) * 360, (k // 4) * 780))
    sheet.save(f'shots/sheet{i // 8 + 1}.jpg', quality=82)
open('shots/log.txt', 'w').write('\n'.join(log) + '\n')
