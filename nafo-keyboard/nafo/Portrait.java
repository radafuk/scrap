// SPDX-License-Identifier: WTFPL
package helium314.keyboard.nafo;
import android.content.*;
import android.graphics.*;
import java.io.*;

public final class Portrait {
    private static volatile Portrait instance;
    Bitmap image;
    float x=.5f, y=.5f, zoom=1;
    int strength=82;
    private final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Matrix transform=new Matrix();
    private final RectF rect=new RectF();
    private final BitmapShader shader;
    static File file(Context c){ return new File(c.getNoBackupFilesDir(),"portrait.png"); }
    static SharedPreferences prefs(Context c){ return c.getSharedPreferences("nafo",0); }
    static Portrait standard(Context c){
        try(InputStream s=c.getAssets().open("fellao-himars.webp")){
            return new Portrait(BitmapFactory.decodeStream(s));
        }catch(IOException e){return new Portrait(null);}
    }
    public static synchronized Portrait current(Context c){
        if(instance==null){
            Bitmap img=BitmapFactory.decodeFile(file(c).getPath());
            Portrait p=img==null?standard(c):new Portrait(img);
            SharedPreferences a=prefs(c);
            p.x=a.getFloat("x",.5f); p.y=a.getFloat("y",.5f);
            p.zoom=a.getFloat("zoom",1); p.strength=a.getInt("strength",82);
            instance=p;
        }
        return instance;
    }
    Portrait(Bitmap b){
        image=b;
        shader=b==null?null:new BitmapShader(b,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
    }
    Portrait copy(){
        Portrait p=new Portrait(image);
        p.x=x;p.y=y;p.zoom=zoom;p.strength=strength;
        return p;
    }
    void save(Context c, boolean custom) throws IOException {
        if(custom){
            File tmp=new File(c.getNoBackupFilesDir(),"portrait.tmp");
            try(OutputStream s=new FileOutputStream(tmp)){
                if(!image.compress(Bitmap.CompressFormat.PNG,100,s))throw new IOException();
            }
            if(!tmp.renameTo(file(c)))throw new IOException();
        } else if(file(c).exists() && !file(c).delete())throw new IOException();
        prefs(c).edit().putFloat("x",x).putFloat("y",y).putFloat("zoom",zoom)
            .putInt("strength",strength).apply();
        instance=copy();
    }
    float scale(float w,float h){return zoom*Math.max(w/image.getWidth(),h/image.getHeight());}
    public void draw(Canvas canvas,float width,float height,float left,float top,float w,float h,float gap,boolean pressed){
        if(shader==null||width<=0||height<=0)return;
        float z=scale(width,height);
        transform.setScale(z,z);
        transform.postTranslate((width-image.getWidth()*z)*x-left,(height-image.getHeight()*z)*y-top);
        shader.setLocalMatrix(transform);
        rect.set(gap,gap,w-gap,h-gap);
        float radius=Math.min(w,h)*.15f;
        brush.setShader(null);
        brush.setColor(pressed?0xff104879:0xff081528);
        canvas.drawRoundRect(rect,radius,radius,brush);
        brush.setShader(shader);
        brush.setAlpha(pressed?30:strength);
        canvas.drawRoundRect(rect,radius,radius,brush);
    }
}
