"""Exercise standalone Android transport and legacy update notices using the shared HUD."""
import asyncio
import json
from pathlib import Path
import subprocess
import sys
import tempfile

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
sys.path.insert(0,str(Path(__file__).resolve().parent))
from aiohttp import ClientSession,web
from host import Host,neutral
from check_browser import CDP

ROOT=Path(__file__).resolve().parents[1]

async def main():
    with tempfile.TemporaryDirectory(prefix='pocketpad-two-android-') as profile,tempfile.TemporaryDirectory() as data:
        host=Host(8884,mock=True,data_dir=data);runner=web.AppRunner(host.app());await runner.setup();await web.TCPSite(runner,'127.0.0.1',8884).start()
        process=subprocess.Popen([r'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe','--headless=new','--disable-gpu','--no-first-run','--no-default-browser-check','--remote-debugging-port=19372',f'--user-data-dir={profile}','about:blank'],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,creationflags=subprocess.CREATE_NO_WINDOW)
        try:
            async with ClientSession() as session:
                for _ in range(100):
                    try:
                        async with session.put('http://localhost:19372/json/new?about:blank') as r:target=await r.json()
                        break
                    except OSError:await asyncio.sleep(.1)
                c=CDP(await session.ws_connect(target['webSocketDebuggerUrl']));await c.command('Page.enable');await c.command('Runtime.enable')
                await c.command('Emulation.setDeviceMetricsOverride',width=932,height=430,deviceScaleFactor=1,mobile=True);await c.command('Emulation.setTouchEmulationEnabled',enabled=True,maxTouchPoints=5)
                await c.command('Page.addScriptToEvaluateOnNewDocument',source="localStorage.setItem('pocketpad-tour-complete','1');window.__reports=[];window.__connected=true;window.PocketPadNative={getPreferences(){return JSON.stringify({animations:false,haptics:false})},tourCompleted(){return true},hasMotion(){return false},bluetoothStatus(){return JSON.stringify({connected:window.__connected,message:'Bluetooth ready'})},bluetoothConnected(){return window.__connected},sendAndroidInput(json){window.__reports.push(JSON.parse(json))},getAndroidLayouts(){return ''},rememberLayouts(json){window.__layouts=JSON.parse(json)},setInputMode(){},fullscreen(){},home(){},clickHaptic(){},connectionCue(){}}")
                await c.command('Page.navigate',url='http://localhost:8884/play?android=1')
                await c.wait("document.querySelectorAll('#playerSurface .control').length>10")
                await c.evaluate("document.querySelector('#startPlaying').click()")
                await c.wait("document.querySelector('#playerOverlay').hidden")
                assert await c.evaluate("document.querySelector('#playerStatus').textContent.includes('Android gamepad')")
                assert host.owner is None and host.state==neutral(),'Standalone Android mode contacted the PC gamepad'
                points=await c.evaluate("['face-A','left-stick'].map(id=>{let r=document.querySelector('#playerSurface [data-id='+id+']').getBoundingClientRect();return {x:r.x+r.width/2,y:r.y+r.height/2,w:r.width}})")
                await c.command('Input.dispatchTouchEvent',type='touchStart',touchPoints=[{'id':1,'x':points[0]['x'],'y':points[0]['y']},{'id':2,'x':points[1]['x']+points[1]['w']*.4,'y':points[1]['y']}])
                await asyncio.sleep(.08)
                assert await c.evaluate("window.__reports.some(s=>s.buttons.includes('A')&&s.lx>.5)"),'Multi-touch did not reach Android native transport'
                await c.command('Input.dispatchTouchEvent',type='touchEnd',touchPoints=[]);await asyncio.sleep(.06)
                assert await c.evaluate("(()=>{let s=window.__reports.at(-1);return s.buttons.length===0&&s.lx===0})()"),'Android controls remained held'
                await c.evaluate("document.querySelector('#playerPresetButton').click();document.querySelectorAll('#playerPresetMenu button')[1].click()")
                await c.wait("document.querySelector('#playerSurface').classList.contains('ps5')")
                assert await c.evaluate("window.__layouts.presets.length===4&&window.__layouts.active===1")
                await c.evaluate("window.dispatchEvent(new Event('pocketpad-pause'))")
                await c.wait("!document.querySelector('#playerOverlay').hidden")
                assert await c.evaluate("(()=>{let s=window.__reports.at(-1);return !s.buttons.length&&['lx','ly','rx','ry','lt','rt'].every(k=>s[k]===0)})()")
                await c.evaluate("document.querySelector('#startPlaying').click();window.__connected=false;window.dispatchEvent(new CustomEvent('pocketpad-bluetooth',{detail:{connected:false,message:'Disconnected'}}))")
                await c.wait("!document.querySelector('#playerOverlay').hidden")
                before=await c.evaluate('window.__reports.length');await asyncio.sleep(.12)
                assert await c.evaluate('window.__reports.length')==before,'Disconnected Android mode kept sending input'
                await c.evaluate("window.__connected=true;window.dispatchEvent(new CustomEvent('pocketpad-bluetooth',{detail:{connected:true}}))")
                assert await c.evaluate("!document.querySelector('#playerOverlay').hidden"),'Bluetooth reconnection silently resumed the game'
                await c.evaluate("document.querySelector('#startPlaying').click()")
                await c.wait("document.querySelector('#playerOverlay').hidden")
                (ROOT/'test-results').mkdir(exist_ok=True);await c.screenshot(ROOT/'test-results/android-to-android-hud.png')
                assert host.owner is None and host.state==neutral()
                # A released, older APK has no native updater. New host assets still notify it.
                await c.command('Emulation.setUserAgentOverride',userAgent='Android PocketPadAndroid/1.3')
                await c.command('Page.navigate',url='http://localhost:8884/play?token='+host.token)
                await c.wait("!!document.querySelector('.companion-update')")
                assert await c.evaluate("document.querySelector('.companion-update').textContent.includes('1.4')")
                await c.evaluate("document.querySelector('.companion-update button').click()")
                assert await c.evaluate("!document.querySelector('.companion-update')")
                assert not c.errors,c.errors
                await c.ws.close()
                print('PASS: two-Android native transport, simultaneous buttons/sticks, neutral release, standalone layout switching, pause, disconnect/reconnect and old-APK update notice.')
        finally:
            process.terminate();await asyncio.to_thread(process.wait,10);await runner.cleanup()

if __name__=='__main__':asyncio.run(main())
