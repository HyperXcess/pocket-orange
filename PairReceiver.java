package local.pocket.orange;

import android.app.*;
import android.content.*;
import android.os.*;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import io.github.muntashirakon.adb.AdbStream;
import io.github.muntashirakon.adb.android.AdbMdns;
import java.math.BigInteger;
import java.security.*;
import java.security.cert.Certificate;
import java.util.Date;
import java.util.concurrent.*;
import javax.security.auth.x500.X500Principal;
import org.bouncycastle.x509.X509V3CertificateGenerator;

/** Non-exported, one-shot pairing in a dedicated process. Never accepts a host or shell command. */
public final class PairReceiver extends BroadcastReceiver {
    private static final String LOCAL="127.0.0.1";
    private static final class Session extends AbsAdbConnectionManager {
        final KeyPair pair;
        final Certificate cert;
        Session() throws Exception{
            setApi(Build.VERSION.SDK_INT);setTimeout(4,TimeUnit.SECONDS);
            setThrowOnUnauthorised(true);
            KeyPairGenerator g=KeyPairGenerator.getInstance("RSA");
            g.initialize(2048);
            pair=g.generateKeyPair();
            X509V3CertificateGenerator builder=new X509V3CertificateGenerator();
            X500Principal name=new X500Principal("CN=Pocket Orange");
            builder.setSerialNumber(BigInteger.ONE);
            builder.setIssuerDN(name);builder.setSubjectDN(name);
            builder.setPublicKey(pair.getPublic());
            builder.setNotBefore(new Date(System.currentTimeMillis()-60000));
            builder.setNotAfter(new Date(System.currentTimeMillis()+300000));
            builder.setSignatureAlgorithm("SHA256withRSA");
            cert=builder.generate(pair.getPrivate());
        }
        protected PrivateKey getPrivateKey(){return pair.getPrivate();}
        protected Certificate getCertificate(){return cert;}
        protected String getDeviceName(){return "PocketOrange";}
    }
    private static int port(Context c,String type) throws Exception{
        BlockingQueue<Integer> found=new LinkedBlockingQueue<>();
        AdbMdns discovery=new AdbMdns(c,type,(addr,port)->{
            if(port>1023&&port<=65535)found.offer(port);
        });
        discovery.start();
        try{
            Integer value=found.poll(4,TimeUnit.SECONDS);
            if(value==null)throw new java.util.concurrent.TimeoutException();
            return value;
        }finally{discovery.stop();}
    }
    private static void grant(Context c,int pairingPort,String code) throws Exception{
        try(Session s=new Session()){
            if(!s.pair(LOCAL,pairingPort,code))return;
            if(!s.connect(LOCAL,port(c,AdbMdns.SERVICE_TYPE_TLS_CONNECT)))return;
            try(AdbStream stream=s.openStream("shell:pm grant local.pocket.orange android.permission.WRITE_SECURE_SETTINGS")){
                for(int i=0;i<30&&!EditorSession.granted(c);i++)Thread.sleep(100);
            }
        }
    }
    @Override public void onReceive(Context context,Intent intent){
        if(!"local.pocket.orange.PAIR".equals(intent.getAction())||EditorSession.granted(context))return;
        ResultReceiver reply=intent.getParcelableExtra("reply");
        int pairingPort=intent.getIntExtra("port",0);
        String code=intent.getStringExtra("code");
        if(reply==null||pairingPort<1024||pairingPort>65535||code==null)return;
        Context c=context.getApplicationContext();
        PendingResult result=goAsync();
        // Drop all in-memory credentials including TLS library caches after this attempt.
        Handler h=new Handler(Looper.getMainLooper());
        Runnable end=()->android.os.Process.killProcess(android.os.Process.myPid());
        h.postDelayed(end,18000);
        new Thread(()->{
            try{
                if(code.matches("[0-9]{6}")&&!c.getSystemService(KeyguardManager.class).isKeyguardLocked())grant(c,pairingPort,code);
            }catch(Exception|LinkageError e){
                android.util.Log.w("PocketSetup",e.getClass().getSimpleName());
            }finally{
                reply.send(0,null);
                result.finish();
                h.postDelayed(end,350);
            }
        },"device-setup").start();
    }
}
