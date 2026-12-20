// LUNAVEL AMIGO, ARIELMOON 2026-12-20. GPL-3.0
package com.simohypers.limusic;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Base64;
import android.widget.*;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class AmigoActivity extends Activity {
    private static final String PUBLIC_KEY="MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAENLDqPYVyzcJdaV/2IWpFjh7vnX+8qNoji7HXajm0R7faPjdzY0LNd+EzVgrSxWP/hMVZuSJUaCs97HLojQQlvA==";
    private static String code(Context c) throws Exception {
        String id=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ANDROID_ID);
        if(id==null || id.trim().isEmpty()) throw new IllegalStateException();
        byte[] digest=MessageDigest.getInstance("SHA-256").digest(("LUNAVEL-AMIGO-v1/"+id).getBytes(UTF_8));
        StringBuilder out=new StringBuilder("LA1");
        for(int i=0;i<16;i++) out.append(String.format(java.util.Locale.ROOT,"%02X",digest[i]));
        return out.toString();
    }
    private static boolean valid(Context c,String token){
        if(token==null || token.length()>160 || !token.startsWith("LV1.")) return false;
        try {
            Signature sig=Signature.getInstance("SHA256withECDSA");
            sig.initVerify(KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(Base64.decode(PUBLIC_KEY,0))));
            sig.update(code(c).getBytes(UTF_8));
            return sig.verify(Base64.decode(token.substring(4),Base64.URL_SAFE));
        } catch(Exception e){return false;}
    }
    static boolean authorized(Context c){
        return valid(c,c.getSharedPreferences("amigo",0).getString("token",""));
    }
    private LinearLayout panel;
    private TextView line(String s,int size,int color){
        TextView v=new TextView(this);
        v.setText(s); v.setTextSize(size); v.setTextColor(color);
        v.setPadding(0,20,0,20); panel.addView(v); return v;
    }
    private Button button(String s){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff5c40b8));
        b.setTextColor(Color.WHITE); panel.addView(b,-1,-2); return b;
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff111326);
        panel=new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL);
        int pad=(int)(24*getResources().getDisplayMetrics().density);
        panel.setPadding(pad,3*pad,pad,3*pad); scroll.addView(panel); setContentView(scroll);
        line("ARIELMOON   /   INFINITY 6.0",13,0xff73e5ef);
        line("LUNAVEL AMIGO",28,Color.WHITE);
        line("1. Enviá este código a quien te regaló la app. Se genera en este celular y solo se comparte cuando vos lo decidís.",17,0xffdddafa);
        final String id;
        try {id=code(this);} catch(Exception e){line("No se pudo identificar el dispositivo. Reiniciá e intentá otra vez.",16,Color.WHITE);return;}
        line(id,16,0xff73e5ef).setTextIsSelectable(true);
        button("Compartir código").setOnClickListener(v->startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,id),"Enviar código")));
        line("2. Pegá la respuesta para activar sin vencimiento.",17,0xffdddafa);
        EditText input=new EditText(this); input.setHint("Activación LV1.…"); input.setMaxLines(4); panel.addView(input);
        Button activate=button("Activar y escuchar");
        TextView status=line("",15,0xffffbf99);
        activate.setOnClickListener(v->{
            String token=input.getText().toString().trim();
            if(!valid(this,token)){status.setText("La respuesta no corresponde a este celular. Revisá que esté completa.");return;}
            if(!getSharedPreferences("amigo",0).edit().putString("token",token).commit()){status.setText("No se pudo guardar. Revisá el espacio disponible.");return;}
            for(String name:new String[]{"com.simohypers.limusic.media3.service.SimpleMediaService","com.simohypers.limusic.media3.service.download.MusicDownloadService","com.simohypers.limusic.media3.carapp.LimusicCarAppService","com.simohypers.limusic.widget.MediaWidgetReceiver","androidx.media3.session.MediaButtonReceiver","androidx.media3.exoplayer.scheduler.PlatformScheduler$PlatformSchedulerService"}){
                getPackageManager().setComponentEnabledSetting(new ComponentName(this,name),PackageManager.COMPONENT_ENABLED_STATE_ENABLED,PackageManager.DONT_KILL_APP);
            }
            startActivity(new Intent(this,MainActivity.class)); finish();
        });
        line("Adaptación de Limusic y SimpMusic · GPLv3 · Sin garantía. Podés modificar y redistribuir la aplicación.",13,0xffaaaace);
    }
}
