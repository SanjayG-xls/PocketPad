using System;
using System.Diagnostics;
using System.Net.Http;
using System.Reflection;
using System.Threading.Tasks;
using System.Windows;
using System.Windows.Controls;

namespace PocketPad {
    public sealed class UpdateTarget {public string version{get;set;} public string url{get;set;}}
    public sealed class ReleaseManifest {public int schema{get;set;} public string summary{get;set;} public string releaseUrl{get;set;} public UpdateTarget desktop{get;set;}}
    public sealed partial class Shell {
        private bool checkingUpdate;
        private string availableUpdate="";
        private void InitializeUpdates(){
            N<CheckBox>("AutoUpdates").IsChecked=experience.checkUpdates;
            N<CheckBox>("AutoUpdates").Checked+=(s,e)=>{experience.checkUpdates=true;Preferences();};
            N<CheckBox>("AutoUpdates").Unchecked+=(s,e)=>{experience.checkUpdates=false;Preferences();};
            Click("CheckUpdates",async()=>await CheckUpdates(true));
            Click("DownloadUpdate",DownloadUpdate);Click("UpdateShortcut",DownloadUpdate);
            N<TextBlock>("UpdateStatus").Text="Desktop "+Assembly.GetExecutingAssembly().GetName().Version.ToString(3)+" · update checks use GitHub.";
        }
        private void DownloadUpdate(){try{Process.Start(new ProcessStartInfo(availableUpdate.Length>0?availableUpdate:"https://github.com/SanjayG-xls/PocketPad/releases/latest"){UseShellExecute=true});}catch(Exception e){Toast(e.Message);}}
        private async Task CheckUpdates(bool manual){
            if(checkingUpdate||smoke||(!manual&&(!experience.checkUpdates||DateTime.UtcNow.Ticks-experience.updateChecked<TimeSpan.FromHours(6).Ticks)))return;
            checkingUpdate=true;if(manual)N<TextBlock>("UpdateStatus").Text="Checking GitHub for updates...";
            try{
                // The bundled engine handles HTTPS with its modern TLS stack.
                using(var client=new HttpClient(new HttpClientHandler{UseProxy=false})){
                    client.Timeout=TimeSpan.FromSeconds(18);
                    ReleaseManifest release=Json.Read<ReleaseManifest>(await client.GetStringAsync(engine.BaseUrl+"/api/update"+(manual?"?refresh=1":"")));
                    Version version;if(release==null||release.schema!=1||release.desktop==null||!Version.TryParse(release.desktop.version,out version)||!release.desktop.url.StartsWith("https://github.com/SanjayG-xls/PocketPad/releases/",StringComparison.Ordinal))throw new Exception("Invalid update information.");
                    if(closing)return;experience.updateChecked=DateTime.UtcNow.Ticks;Preferences();
                    if(version>Assembly.GetExecutingAssembly().GetName().Version){
                        availableUpdate=release.desktop.url;N<TextBlock>("UpdateStatus").Text="PocketPad "+version+" is available. "+release.summary;
                        N<Button>("DownloadUpdate").Content="Download update";N<Button>("DownloadUpdate").Visibility=Visibility.Visible;N<Button>("UpdateShortcut").Visibility=Visibility.Visible;
                        if(manual)Toast("A new version is available. Choose Download update.");
                    }else N<TextBlock>("UpdateStatus").Text="PocketPad is up to date · Desktop "+version+".";
                }
            }catch{if(manual){availableUpdate="";N<TextBlock>("UpdateStatus").Text="Could not check for updates. Check your internet connection or view GitHub Releases.";N<Button>("DownloadUpdate").Content="View releases";N<Button>("DownloadUpdate").Visibility=Visibility.Visible;}}
            finally{checkingUpdate=false;}
        }
    }
}
