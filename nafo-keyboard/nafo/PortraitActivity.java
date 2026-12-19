// SPDX-License-Identifier: WTFPL
package helium314.keyboard.nafo;
import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;

public final class PortraitActivity extends Activity {
    private Portrait p;
    private Preview preview;
    private boolean custom;
    private SeekBar intensity;
    private int dp(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
    private void label(LinearLayout l,String s,int size){
        TextView t=new TextView(this); t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);
        t.setPadding(0,dp(9),0,dp(9)); l.addView(t);
    }
    private void button(LinearLayout l,String text,View.OnClickListener action){
        Button b=new Button(this);b.setText(text);b.setOnClickListener(action);l.addView(b,-1,-2);
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        p=Portrait.current(this).copy();custom=Portrait.file(this).exists();
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xff0a1626);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;
        });
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL); l.setPadding(dp(16),dp(12),dp(16),dp(20));
        scroll.addView(l); setContentView(scroll);
        label(l,"NAFO  /  Profile picture",23);
        label(l,"Drag to position. Pinch to zoom. The preview uses a sample English layout.",15);
        preview=new Preview();l.addView(preview,-1,-2);
        label(l,"Picture intensity",16);
        intensity=new SeekBar(this);intensity.setMax(100);intensity.setProgress(p.strength);
        intensity.setContentDescription("Picture intensity");
        intensity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int i,boolean user){p.strength=i;preview.invalidate();}
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });
        l.addView(intensity,-1,dp(48));
        button(l,"Choose picture",v->{
            try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),10);}
            catch(android.content.ActivityNotFoundException e){error("No document picker available");}
        });
        button(l,"Restore HIMARS Fella",v->{
            p=Portrait.standard(this);custom=false;intensity.setProgress(p.strength);preview.invalidate();
        });
        button(l,"Save",v->{
            try{p.save(this,custom);finish();}
            catch(IOException e){error("Could not save picture");}
        });
        label(l,"NAFO test build based on HeliBoard 4.2 (GPLv3). Default image shared by @DefenceU on 28 August 2022. Your chosen picture stays on this device.",13);
    }
    private void error(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
    private Bitmap load(Uri uri) throws IOException {
        if(Build.VERSION.SDK_INT>=28){
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,src)->{
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                int max=Math.max(info.getSize().getWidth(),info.getSize().getHeight());
                decoder.setTargetSampleSize(Math.max(1,(max+1599)/1600));
            });
        }
        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
        try(InputStream s=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(s,null,opts);}
        opts.inJustDecodeBounds=false;opts.inSampleSize=1;
        while(Math.max(opts.outHeight,opts.outWidth)/opts.inSampleSize>1600)opts.inSampleSize*=2;
        try(InputStream s=getContentResolver().openInputStream(uri)){return BitmapFactory.decodeStream(s,null,opts);}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=10||result!=RESULT_OK||data==null||data.getData()==null)return;
        new Thread(()->{
            try{
                Bitmap b=load(data.getData());if(b==null)throw new IOException();
                runOnUiThread(()->{
                    p=new Portrait(b);p.strength=intensity.getProgress();custom=true;preview.invalidate();
                });
            }catch(Exception e){runOnUiThread(()->error("Could not read this image"));}
        }).start();
    }
    private final class Preview extends View {
        float lastX,lastY;
        final Paint t=new Paint(Paint.ANTI_ALIAS_FLAG);
        final ScaleGestureDetector pinch=new ScaleGestureDetector(PortraitActivity.this,
            new ScaleGestureDetector.SimpleOnScaleGestureListener(){
                @Override public boolean onScale(ScaleGestureDetector d){
                    p.zoom=Math.max(1,Math.min(5,p.zoom*d.getScaleFactor())); invalidate();return true;
                }
            });
        Preview(){super(PortraitActivity.this); t.setColor(Color.WHITE);t.setTextAlign(Paint.Align.CENTER);}
        @Override protected void onMeasure(int spec,int h){
            int w=MeasureSpec.getSize(spec);setMeasuredDimension(w,Math.round(w*.41f));
        }
        @Override protected void onDraw(Canvas c){
            String[] rows={"qwertyuiop","asdfghjkl","zxcvbnm"};
            float w=getWidth()/10f,h=getHeight()/3f;
            t.setTextSize(w*.54f);
            for(int r=0;r<3;r++)for(int j=0;j<rows[r].length();j++){
                float x=(j+(10-rows[r].length())*.5f)*w,y=r*h;
                c.save();c.translate(x,y);
                p.draw(c,getWidth(),getHeight(),x,y,w,h,dp(1),false);
                c.drawText(rows[r],j,j+1,w/2,h*.63f,t);c.restore();
            }
        }
        float clamp(float x){return Math.max(0,Math.min(1,x));}
        @Override public boolean onTouchEvent(MotionEvent e){
            getParent().requestDisallowInterceptTouchEvent(true);
            pinch.onTouchEvent(e);
            if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&e.getPointerCount()==1&&p.image!=null){
                float z=p.scale(getWidth(),getHeight());
                float dx=p.image.getWidth()*z-getWidth(),dy=p.image.getHeight()*z-getHeight();
                if(dx>1)p.x=clamp(p.x-(e.getX()-lastX)/dx);
                if(dy>1)p.y=clamp(p.y-(e.getY()-lastY)/dy);
                invalidate();
            }
            int i=e.getActionMasked()==MotionEvent.ACTION_POINTER_UP&&e.getActionIndex()==0?1:0;
            lastX=e.getX(i);lastY=e.getY(i);return true;
        }
    }
}
