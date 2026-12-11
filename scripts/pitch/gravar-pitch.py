#!/usr/bin/env python3
"""Controla screenrecord e um roteiro Compose restrito à MainActivity real.
Sem fixtures por SQL/DAO e sem alteração de código de produção.
"""
import argparse, json, pathlib, re, subprocess, time
parser=argparse.ArgumentParser()
parser.add_argument('--metodo',choices=['gravarFluxosLocaisReais','retomarConfiguracoesDaFixtureJaCriada'],default='gravarFluxosLocaisReais')
args=parser.parse_args()

SERIAL='emulator-5564'
BASE=pathlib.Path('.gradle/pitch');BASE.mkdir(parents=True,exist_ok=True)
RUN='pitch-20261019-'+str(int(time.time()))
RAW=pathlib.Path('videos/pitch-ampara/brutos')/RUN;RAW.mkdir(parents=True,exist_ok=True)
DEVICE='/sdcard/Movies/'+RUN
EXT='/sdcard/Android/data/com.example.ampara/files/'

def adb(*args,check=True,timeout=40):
    p=subprocess.run(['adb','-s',SERIAL,*args],capture_output=True,text=True,timeout=timeout)
    if check and p.returncode:raise RuntimeError('Falha ADB: '+str(args[:2]))
    return p.stdout.strip()

assert 'Ampara_Integrada35' in adb('emu','avd','name')
assert adb('shell','settings','get','global','wifi_on')=='0'
assert adb('shell','settings','get','global','mobile_data')=='0'
assert not adb('shell','pidof','screenrecord',check=False)
adb('shell','mkdir','-p',DEVICE)
log=open(BASE/'gravacao.log','w')
runner=subprocess.Popen(['adb','-s',SERIAL,'shell','am','instrument','-w','-e','class',
    'com.example.ampara.PitchGravacaoTest#'+args.metodo,'-e','avdIsolado','Ampara_Integrada35',
    '-e','pitchRun',RUN,'com.example.ampara.test/androidx.test.runner.AndroidJUnitRunner'],stdout=log,stderr=subprocess.STDOUT)
recorder=None;pid=None;ultimo=None;inicio=time.monotonic();video_log=None
def parar():
    global recorder,pid,video_log
    if pid:
        adb('shell','kill','-2',pid,check=False)
    if recorder:
        try:recorder.wait(timeout=15)
        except subprocess.TimeoutExpired:raise RuntimeError('screenrecord não finalizou; gravação preservada no AVD.')
    if video_log:video_log.close()
    recorder=None;pid=None;video_log=None
try:
    while runner.poll() is None:
        if time.monotonic()-inicio>1000:raise RuntimeError('Roteiro excedeu limite de segurança.')
        txt=adb('exec-out','cat',EXT+'pitch-step.json',check=False)
        try:s=json.loads(txt)
        except json.JSONDecodeError:time.sleep(.4);continue
        if s.get('run')!=RUN or s==ultimo:time.sleep(.3);continue
        nome=s['nome'];acao=s['acao']
        assert re.fullmatch(r'[a-zA-Z0-9_-]+',nome)
        if acao=='start':
            assert recorder is None
            assert not adb('shell','pidof','screenrecord',check=False)
            video_log=open(BASE/('screenrecord-'+nome+'.log'),'w')
            recorder=subprocess.Popen(['adb','-s',SERIAL,'shell','screenrecord','--size','720x1280',
                '--bit-rate','5000000','--time-limit','180',DEVICE+'/'+nome+'.mp4'],stdout=video_log,stderr=subprocess.STDOUT)
            for _ in range(30):
                pid=adb('shell','pidof','screenrecord',check=False)
                if pid:break
                if recorder.poll() is not None:raise RuntimeError('screenrecord recusou a captura.')
                time.sleep(.2)
            assert pid and re.fullmatch('[0-9]+',pid)
            time.sleep(.5)
        elif acao=='stop':
            parar()
            adb('pull',DEVICE+'/'+nome+'.mp4',str(RAW/(nome+'.mp4')))
            assert (RAW/(nome+'.mp4')).stat().st_size>4096
            print('Gravado:',nome,flush=True)
        else:raise RuntimeError('Comando não reconhecido.')
        token=RUN+':'+acao+':'+nome
        adb('shell',f"printf %s '{token}' > '{EXT}pitch-ack.txt'")
        ultimo=s
    log.flush()
    adb('pull',EXT+'pitch-gravacao.json',str(RAW/'evidencias.json'),check=False)
    saida=(BASE/'gravacao.log').read_text()
    (BASE/'run.json').write_text(json.dumps({'run':RUN,'brutos':str(RAW),'concluido':'OK (1 test)' in saida},indent=2))
    if 'OK (1 test)' not in saida:raise RuntimeError('Roteiro incompleto: consultar .gradle/pitch/gravacao.log; brutos preservados.')
    print('CAPTAÇÃO CONCLUÍDA:',RAW,flush=True)
finally:
    if recorder:parar()
    log.close()
