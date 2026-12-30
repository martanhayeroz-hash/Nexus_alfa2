package com.nexus.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.StatFs;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.view.Gravity;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

public class MainActivity extends Activity {
    private static final int PICK_ZIP_FILES = 101;
    private static final int CREATE_ZIP = 102;
    private static final int CREATE_QR_PNG = 103;
    private static final int BG = Color.rgb(9,13,11);
    private static final int CARD = Color.rgb(20,27,23);
    private static final int WHITE = Color.rgb(241,245,242);
    private static final int MUTED = Color.rgb(157,171,162);
    private int green = Color.rgb(53,208,127);
    private LinearLayout root;
    private ArrayList<Uri> zipUris = new ArrayList<>();
    private Bitmap qrBitmap;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences p = getSharedPreferences("nexus", MODE_PRIVATE);
        green = p.getInt("accent", green);
        home();
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0,5,0,5);
        return t;
    }

    private void begin(String subtitle) {
        ScrollView sc = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,22,18,28);
        root.setBackgroundColor(BG);
        sc.addView(root);
        setContentView(sc);
        root.addView(label("NEXUS",30,WHITE,true));
        root.addView(label(subtitle,12,green,true));
    }

    private void card(String title, String desc, Runnable click) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(15,12,15,12);
        c.setBackgroundColor(CARD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,7,0,3);
        root.addView(c,lp);
        c.addView(label(title,17,WHITE,true));
        c.addView(label(desc,13,MUTED,false));
        if (click != null) c.setOnClickListener(v -> click.run());
    }

    private void btn(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s); b.setAllCaps(false); b.setTextColor(Color.BLACK);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,7,0,3); root.addView(b,lp);
        b.setOnClickListener(v -> r.run());
    }

    private void home() {
        begin("HARDWARE INTELLIGENCE  •  MOBILE EXPERT");
        root.addView(label("Your phone. Understood.",21,WHITE,true));
        card("Hardware Info","مدل دستگاه، اندروید، RAM و فضای ذخیره‌سازی",this::hardware);
        card("NEXUS Monitor","معرفی پایش منابع؛ داده‌های زنده عمیق هنوز محدودیت اندروید دارند.",()->info("NEXUS Monitor","این صفحه فعلاً راهنماست. برای پایش واقعی باید داده‌های مجاز هر دستگاه پیاده‌سازی و آزمایش شود."));
        card("NEXUS Benchmark","آزمون عملکرد محلی و قابل تکرار",()->info("Benchmark","نسخه فعلی امتیاز ساختگی تولید نمی‌کند. آزمون واقعی در مرحله بعد اضافه می‌شود."));
        card("NEXUS Battery Lab","اطلاعات باتری قابل دسترس",()->info("Battery Lab","سلامت و چرخه باتری در همه گوشی‌ها در دسترس برنامه‌های عادی نیست."));
        card("NEXUS Game Lab","راهنمای سازگاری و تنظیمات بازی",()->info("Game Lab","راهنمای بازی و تنظیمات پیشنهادی در نسخه بعدی پیاده‌سازی می‌شود."));
        card("NEXUS AI","دستیار متخصص موبایل",()->info("NEXUS AI","برای فعال‌سازی باید API امن روی سرور خودت بسازی. کلید AI نباید داخل APK باشد."));
        card("NEXUS Social","دوستان، چت، گروه‌ها و کانال‌ها",()->info("NEXUS Social","این بخش به احراز هویت، دیتابیس، Realtime و ذخیره‌سازی امن نیاز دارد."));
        card("Wallet & Premium","توکن، هدیه اشتراک و پرداخت",()->info("Wallet & Premium","موجودی واقعی و هدیه تا زمان پیاده‌سازی بک‌اند فعال نیستند. هیچ پرداخت واقعی انجام نمی‌شود."));
        card("ZIP Manager","انتخاب فایل و ساخت ZIP روی گوشی",this::zipTool);
        card("QR Studio","ساخت QR و ذخیره تصویر",this::qrTool);
        card("Media Editor","فشرده‌سازی و ویرایش عکس و ویدئو",()->info("Media Editor","این ابزار هنوز پیاده‌سازی نشده است؛ صفحه فعلی فقط توضیح قابلیت است."));
        card("Appearance","انتخاب رنگ و ذخیره تنظیمات",this::appearance);
        card("Feedback","ثبت محلی ایده، اعتراض یا گزارش باگ",this::feedback);
        card("Security Center","مدیریت تخلف، مدرک و اعتراض",()->info("Security Center","پنل مالک آنلاین نیست. تصمیم‌های امنیتی باید با شواهد قابل بررسی و امکان اعتراض انجام شوند."));
        card("راهنما و درباره NEXUS","وضعیت واقعی قابلیت‌ها و توضیحات",()->info("درباره NEXUS","NEXUS 0.2 Alpha است. صفحات نمایشی به‌عنوان قابلیت آنلاین فعال جا زده نمی‌شوند."));
        root.addView(label("NEXUS • 0.2 ALPHA",11,MUTED,false));
    }

    private void info(String title, String desc) {
        begin(title); root.addView(label(desc,16,WHITE,false)); btn("بازگشت به خانه",this::home);
    }

    private void hardware() {
        begin("HARDWARE INFO");
        card("مدل",Build.MANUFACTURER+" "+Build.MODEL,null);
        card("Android","Android "+Build.VERSION.RELEASE+" • API "+Build.VERSION.SDK_INT,null);
        card("Build",Build.BOARD+" • "+Build.DEVICE,null);
        card("CPU architecture",System.getProperty("os.arch","Unknown"),null);
        long ram=readRam();
        card("RAM کل (تخمینی)",ram>0?fmt(ram):"در دسترس نیست",null);
        StatFs fs=new StatFs(getFilesDir().getAbsolutePath());
        card("حافظه کل",fmt(fs.getTotalBytes()),null);
        card("حافظه آزاد",fmt(fs.getAvailableBytes()),null);
        card("محدودیت","جزئیات GPU، دمای CPU و برخی داده‌های باتری ممکن است توسط اندروید یا سازنده محدود شوند.",null);
        btn("بازگشت",this::home);
    }

    private long readRam() {
        try {
            BufferedReader r=new BufferedReader(new FileReader("/proc/meminfo"));
            String line=r.readLine(); r.close();
            if(line!=null) return Long.parseLong(line.split("\\s+")[1])*1024L;
        } catch(Exception ignored) {}
        return -1;
    }
    private String fmt(long b) { return String.format(Locale.US,"%.2f GB",b/(1024d*1024d*1024d)); }

    private void appearance() {
        begin("APPEARANCE");
        root.addView(label("رنگ تأکیدی برنامه را انتخاب کن:",16,WHITE,true));
        int[] colors={Color.rgb(53,208,127),Color.WHITE,Color.rgb(230,65,75)};
        String[] names={"سبز","سفید","قرمز"};
        for(int i=0;i<colors.length;i++){
            final int color=colors[i];
            btn(names[i],()->{
                green=color;
                getSharedPreferences("nexus",MODE_PRIVATE).edit().putInt("accent",color).apply();
                Toast.makeText(this,"رنگ ذخیره شد",Toast.LENGTH_SHORT).show();
                appearance();
            });
        }
        card("ذخیره‌سازی","رنگ انتخابی روی همین دستگاه ذخیره می‌شود.",null);
        btn("بازگشت",this::home);
    }

    private void feedback() {
        begin("NEXUS FEEDBACK");
        root.addView(label("این نسخه پیام را فقط روی گوشی ذخیره می‌کند؛ برای ارسال به مالک باید سرور وصل شود.",13,MUTED,false));
        Spinner sp=new Spinner(this);
        String[] kinds={"پیشنهاد یا ایده","اعتراض یا انتقاد","گزارش باگ","پیام به مالک"};
        sp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,kinds));
        root.addView(sp);
        EditText msg=new EditText(this);
        msg.setTextColor(WHITE); msg.setHintTextColor(MUTED); msg.setHint("پیامت را بنویس...");
        msg.setMinLines(4); msg.setGravity(Gravity.TOP); msg.setBackgroundColor(CARD);
        root.addView(msg,new LinearLayout.LayoutParams(-1,-2));
        btn("ذخیره پیش‌نویس روی گوشی",()->{
            String value=msg.getText().toString().trim();
            if(value.isEmpty()){toast("پیام خالی است");return;}
            SharedPreferences p=getSharedPreferences("feedback",MODE_PRIVATE);
            String old=p.getString("items","");
            String entry=kinds[sp.getSelectedItemPosition()]+": "+value;
            p.edit().putString("items",old+"\n\n"+entry).apply();
            msg.setText("");
            toast("پیش‌نویس روی گوشی ذخیره شد؛ هنوز برای مالک ارسال نشده.");
        });
        String saved=getSharedPreferences("feedback",MODE_PRIVATE).getString("items","");
        if(!saved.isEmpty()) card("پیش‌نویس‌های ذخیره‌شده",saved,null);
        btn("بازگشت",this::home);
    }

    private void zipTool() {
        begin("NEXUS ZIP MANAGER");
        root.addView(label("فایل‌ها را انتخاب کن و یک فایل ZIP بساز.",14,WHITE,false));
        btn("انتخاب فایل‌ها",()->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*"); i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i,PICK_ZIP_FILES);
        });
        card("وضعیت انتخاب",zipUris.size()+" فایل انتخاب شده",null);
        btn("ساخت و ذخیره ZIP",()->{
            if(zipUris.isEmpty()){toast("اول فایل انتخاب کن");return;}
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType("application/zip"); i.putExtra(Intent.EXTRA_TITLE,"NEXUS-archive.zip");
            startActivityForResult(i,CREATE_ZIP);
        });
        card("نکته","ZIP همیشه فایل‌هایی مثل JPG و MP4 را کوچک‌تر نمی‌کند. فایل‌های اصلی حذف نمی‌شوند.",null);
        btn("بازگشت",this::home);
    }

    private void makeZip(Uri dest) {
        try(OutputStream raw=getContentResolver().openOutputStream(dest);
            ZipOutputStream out=new ZipOutputStream(raw)) {
            int n=0;
            for(Uri uri:zipUris){
                String name="file_"+(++n);
                try {
                    android.database.Cursor c=getContentResolver().query(uri,null,null,null,null);
                    if(c!=null){int ix=c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME); if(c.moveToFirst()&&ix>=0) name=c.getString(ix); c.close();}
                } catch(Exception ignored){}
                out.putNextEntry(new ZipEntry(name));
                try(InputStream in=getContentResolver().openInputStream(uri)){
                    byte[] buf=new byte[8192]; int len;
                    while((len=in.read(buf))>0) out.write(buf,0,len);
                }
                out.closeEntry();
            }
            toast("فایل ZIP ساخته شد.");
        } catch(Exception e){toast("ساخت ZIP ناموفق بود: "+e.getMessage());}
    }

    private void qrTool() {
        begin("NEXUS QR STUDIO");
        root.addView(label("متن یا لینک را وارد کن:",15,WHITE,true));
        EditText input=new EditText(this);
        input.setSingleLine(false); input.setMinLines(2); input.setTextColor(WHITE);
        input.setHintTextColor(MUTED); input.setHint("https://example.com");
        input.setBackgroundColor(CARD); root.addView(input);
        ImageView preview=new ImageView(this);
        preview.setAdjustViewBounds(true);
        root.addView(preview,new LinearLayout.LayoutParams(-1,520));
        btn("ساخت QR",()->{
            String value=input.getText().toString().trim();
            if(value.isEmpty()){toast("متن یا لینک را وارد کن");return;}
            try{
                BitMatrix matrix=new MultiFormatWriter().encode(value,BarcodeFormat.QR_CODE,600,600);
                Bitmap bmp=Bitmap.createBitmap(600,600,Bitmap.Config.ARGB_8888);
                for(int y=0;y<600;y++) for(int x=0;x<600;x++) bmp.setPixel(x,y,matrix.get(x,y)?Color.BLACK:Color.WHITE);
                qrBitmap=bmp; preview.setImageBitmap(bmp);
            }catch(Exception e){toast("ساخت QR ناموفق بود.");}
        });
        btn("ذخیره QR به‌صورت PNG",()->{
            if(qrBitmap==null){toast("اول QR بساز");return;}
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.setType("image/png"); i.putExtra(Intent.EXTRA_TITLE,"NEXUS-QR.png");
            startActivityForResult(i,CREATE_QR_PNG);
        });
        btn("بازگشت",this::home);
    }

    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        if(requestCode==PICK_ZIP_FILES){
            zipUris.clear();
            if(data.getClipData()!=null){
                for(int i=0;i<data.getClipData().getItemCount();i++) zipUris.add(data.getClipData().getItemAt(i).getUri());
            } else zipUris.add(uri);
            toast(zipUris.size()+" فایل انتخاب شد");
            zipTool();
        } else if(requestCode==CREATE_ZIP){
            makeZip(uri);
        } else if(requestCode==CREATE_QR_PNG && qrBitmap!=null){
            try(OutputStream out=getContentResolver().openOutputStream(uri)){
                qrBitmap.compress(Bitmap.CompressFormat.PNG,100,out); toast("QR ذخیره شد.");
            }catch(Exception e){toast("ذخیره QR ناموفق بود.");}
        }
    }
}
