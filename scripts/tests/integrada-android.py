#!/usr/bin/env python3
"""Somente novos AVDs 5562/5564; sem clear/uninstall. Evidências locais, não segredos."""
import pathlib,subprocess,sys,time
api=int(sys.argv[1]); assert api in (33,35)
serial={33:'emulator-5562',35:'emulator-5564'}[api]
root=pathlib.Path('.gradle/execucao-integrada')/f'api{api}';root.mkdir(parents=True,exist_ok=True)
def adb(*args,check=True,timeout=45):
 r=subprocess.run(['adb','-s',serial,*args],text=True,capture_output=True,timeout=timeout)
 if check and r.returncode:raise RuntimeError('ADB falhou: '+str(args[:3]))
 return r.stdout
for _ in range(360):
 if adb('shell','getprop','sys.boot_completed',check=False).strip()=='1':break
 time.sleep(1)
else:raise RuntimeError('Boot incompleto; não redefinir AVD')
assert f'Ampara_Integrada{api}' in adb('emu','avd','name')
assert int(adb('shell','getprop','ro.build.version.sdk').strip())==api
for apk in ('app/build/outputs/apk/debug/app-debug.apk','app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk'):
 assert 'Success' in adb('install','-r',apk,timeout=90)
def instrument(label,classes,phase=None):
 args=['shell','am','instrument','-w','-e','class',classes]
 if phase:args+=['-e','fase',phase]
 args+=['com.example.ampara.test/androidx.test.runner.AndroidJUnitRunner']
 text=adb(*args,timeout=240);(root/(label+'.txt')).write_text(text)
 if 'OK (' not in text or 'FAILURES!!!' in text:raise RuntimeError('Teste falhou: '+label)
 print('API',api,label,'OK',flush=True)
compat='com.example.ampara.CompatibilidadeAndroid13Test'
alarmes='com.example.ampara.AlarmesLocaisTest'
adb('shell','pm','grant','com.example.ampara','android.permission.POST_NOTIFICATIONS')
adb('shell','appops','set','com.example.ampara','SCHEDULE_EXACT_ALARM','allow')
instrument('01-concedido',compat,'concedido')
instrument('02-alarmes-preparar',alarmes,'preparar')
adb('shell','input','keyevent','HOME');adb('shell','am','kill','com.example.ampara')
# Primeiro disparo em até 60 s, segundo em até 120 s. Não adiantar relógio/forçar receiver.
for i in range(7):
 time.sleep(20);print('API',api,'aguardando alarmes reais',20*(i+1),'s',flush=True)
instrument('03-alarmes-verificar',alarmes,'verificar')
adb('shell','pm','revoke','com.example.ampara','android.permission.POST_NOTIFICATIONS')
adb('shell','appops','set','com.example.ampara','SCHEDULE_EXACT_ALARM','deny')
instrument('04-negado-revogado',compat,'negado')
adb('shell','pm','grant','com.example.ampara','android.permission.POST_NOTIFICATIONS')
adb('shell','appops','set','com.example.ampara','SCHEDULE_EXACT_ALARM','allow')
instrument('05-reconcedido',compat,'concedido')
instrument('06-restaurar',alarmes,'restaurar')
instrument('07-fluxos','com.example.ampara.SegurancaUiTest,com.example.ampara.CuidadorFluxoTest#onboardingCuidadorConfiguracoesRedeERecriacao,com.example.ampara.AcessibilidadeUiTest')
print('API',api,'CONCLUIDA; 9 casos em 7 invocações; 2 notificações reais verificadas',flush=True)
