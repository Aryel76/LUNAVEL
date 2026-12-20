using System;
using System.IO;
using System.Drawing;
using System.Text;
using System.Text.RegularExpressions;
using System.Windows.Forms;
using System.Security.Cryptography;
[assembly:System.Reflection.AssemblyCompany("ARIELMOON")]
[assembly:System.Reflection.AssemblyProduct("LUNAVEL AMIGO")]
[assembly:System.Reflection.AssemblyVersion("2.0.0.0")]
class Activador:Form {
 static byte[] Integer(byte[] sig,int start) {
   int i=start,end=i+32;
   while(i<end-1 && sig[i]==0)i++;
   int pad=sig[i]>=128?1:0;
   byte[] a=new byte[2+pad+end-i];a[0]=2;a[1]=(byte)(a.Length-2);
   Array.Copy(sig,i,a,2+pad,end-i);return a;
 }
 static string Sign(byte[] blob,string code){
   using(CngKey key=CngKey.Import(blob,CngKeyBlobFormat.EccPrivateBlob))
   using(ECDsaCng signer=new ECDsaCng(key)){
     signer.HashAlgorithm=CngAlgorithm.Sha256;
     byte[] data=Encoding.ASCII.GetBytes(code),raw=signer.SignData(data);
     if(raw.Length!=64 || !signer.VerifyData(data,raw) || signer.VerifyData(Encoding.ASCII.GetBytes(code+"X"),raw))throw new Exception("Error al validar la firma.");
     byte[] r=Integer(raw,0),s=Integer(raw,32);
     byte[] der=new byte[2+r.Length+s.Length];der[0]=48;der[1]=(byte)(der.Length-2);
     r.CopyTo(der,2);s.CopyTo(der,2+r.Length);
     return "LV1."+Convert.ToBase64String(der).TrimEnd('=').Replace('+','-').Replace('/','_');
   }
 }
 static byte[] Key(){
   using(Stream st=typeof(Activador).Assembly.GetManifestResourceStream("firma"))
   using(BinaryReader b=new BinaryReader(st))return b.ReadBytes(104);
 }
 T Add<T>(T c,int y,int h,string title) where T:Control{
   c.Text=title;c.SetBounds(28,y,554,h);Controls.Add(c);return c;
 }
 Button ActionButton(int y,string text){
   Button b=Add(new Button(),y,42,text);b.FlatStyle=FlatStyle.Flat;b.FlatAppearance.BorderSize=0;
   b.BackColor=Color.FromArgb(94,64,182);b.ForeColor=Color.White;return b;
 }
 Activador(){
   Text="LUNAVEL AMIGO  |  ARIELMOON";Font=new Font("Segoe UI",11);
   BackColor=Color.FromArgb(22,23,43);ForeColor=Color.White;
   ClientSize=new Size(610,465);FormBorderStyle=FormBorderStyle.FixedDialog;MaximizeBox=false;StartPosition=FormStartPosition.CenterScreen;
   Add(new Label(),20,42,"LUNAVEL AMIGO").Font=new Font("Segoe UI",19,FontStyle.Bold);
   Add(new Label(),69,29,"1. Pegá el código LA1 de tu amigo acá.");
   TextBox input=Add(new TextBox(),100,32,"");input.MaxLength=512;
   Button gen=ActionButton(144,"Generar activación permanente");AcceptButton=gen;
   Add(new Label(),205,30,"2. Enviá esta respuesta a tu amigo.");
   TextBox output=Add(new TextBox{Multiline=true,ReadOnly=true},237,75,"");
   Button copy=ActionButton(326,"Copiar respuesta");copy.Enabled=false;
   Label status=Add(new Label(),386,66,"Privado  •  Guardá este programa solo para vos.");status.ForeColor=Color.Aquamarine;
   input.TextChanged+=delegate{output.Clear();copy.Enabled=false;status.Text="";};
   gen.Click+=delegate{
     string code=Regex.Replace(input.Text,@"\s","").ToUpperInvariant();
     if(!Regex.IsMatch(code,"^LA1[0-9A-F]{32}$")){status.Text="Revisá el código. Debe comenzar con LA1 y tener 35 caracteres.";return;}
     try{output.Text=Sign(Key(),code);copy.Enabled=true;status.Text="Listo. Enviá solamente la respuesta LV1.";}
     catch(Exception e){status.Text="Error de firma. "+e.Message;}
   };
   copy.Click+=delegate{output.Focus();output.SelectAll();try{Clipboard.SetText(output.Text);status.Text="Respuesta copiada. Pegala con Ctrl+V en el chat.";}catch{status.Text="Portapapeles ocupado. Presioná Ctrl+C para copiar.";}};
 }
 [STAThread] static int Main(string[] args){
   try{
     if(args.Length==1 && args[0]=="prueba"){
       using(ECDsaCng test=new ECDsaCng(256)){
         if(Key().Length!=104)return 3;
         Sign(test.Key.Export(CngKeyBlobFormat.EccPrivateBlob),"LA1"+new string('A',32));
         using(Activador f=new Activador()){f.CreateControl();}
       }return 0;
     }
     Application.EnableVisualStyles();Application.Run(new Activador());return 0;
   }catch(Exception e){if(args.Length==0)MessageBox.Show(e.ToString(),"LUNAVEL AMIGO");return 1;}
 }
}
