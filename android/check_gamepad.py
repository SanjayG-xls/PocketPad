"""Run the production Java HID encoder on a JVM and decode its reports independently."""
from pathlib import Path
import os
import struct
import subprocess
import tempfile

root=Path(__file__).resolve().parents[1]
java=Path(os.environ.get('JAVA_HOME',str(Path(os.environ['LOCALAPPDATA'])/'Programs/STM32CubeMX/jre')))/'bin'
source=root/'android/app/src/main/java/io/pocketpad/app/GamepadReport.java'
with tempfile.TemporaryDirectory(prefix='pocketpad-hid-report-') as folder:
    work=Path(folder)
    harness=work/'Check.java'
    harness.write_text('''import io.pocketpad.app.GamepadReport;
public class Check {
 static void emit(byte[] report){for(byte b:report)System.out.printf("%02x",b&255);System.out.println();}
 public static void main(String[] args){
  emit(GamepadReport.neutral());
  emit(GamepadReport.encode(new String[]{"A","X","Y","LB","BACK","L3","UP","RIGHT"},1,-1,.5,-.5,.25,1));
  emit(GamepadReport.encode(new String[]{"UP","DOWN","LEFT","RIGHT"},Double.NaN,Double.POSITIVE_INFINITY,2,-2,-1,Double.NaN));
  for(String b:new String[]{"A","B","X","Y","LB","RB","BACK","START","GUIDE","L3","R3"})emit(GamepadReport.encode(new String[]{b},0,0,0,0,0,0));
  for(String[] hat:new String[][]{{"UP"},{"UP","RIGHT"},{"RIGHT"},{"DOWN","RIGHT"},{"DOWN"},{"DOWN","LEFT"},{"LEFT"},{"UP","LEFT"}})emit(GamepadReport.encode(hat,0,0,0,0,0,0));
  emit(GamepadReport.DESCRIPTOR);
 }
}''',encoding='utf-8')
    subprocess.run([str(java/'javac.exe'),'-d',folder,str(source),str(harness)],check=True)
    lines=subprocess.check_output([str(java/'java.exe'),'-cp',folder,'Check'],text=True).splitlines()
    reports=[struct.unpack('<HBhhhhBB',bytes.fromhex(line)) for line in lines[:-1]]
    assert reports[0]==(0,8,0,0,0,0,0,0)
    assert reports[1]==(1+8+16+64+1024+8192+512,1,32767,-32767,16384,-16383,64,255),reports[1]
    assert reports[2]==(0,8,0,0,32767,-32767,0,0)
    for report,bit in zip(reports[3:14],[0,1,3,4,6,7,10,11,12,13,14]):assert report[0]==1<<bit
    assert [report[1] for report in reports[14:22]]==list(range(8))
    # Independently read HID short items: report ID, sizes and input fields.
    descriptor=bytes.fromhex(lines[-1]);size=count=bits=report_id=0;i=0
    while i<len(descriptor):
        item=descriptor[i];i+=1;n=[0,1,2,4][item&3];value=int.from_bytes(descriptor[i:i+n],'little');i+=n
        if item&0xfc==0x74:size=value
        elif item&0xfc==0x94:count=value
        elif item&0xfc==0x84:report_id=value
        elif item&0xfc==0x80:bits+=size*count
    assert bits==104 and report_id==1,(bits,report_id)
print('PASS: production Java HID descriptor, Android button usages, all D-pad directions, analog sticks/triggers, clamping and neutral packets.')
