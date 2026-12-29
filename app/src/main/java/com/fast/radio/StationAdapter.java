package com.fast.radio;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;

public class StationAdapter extends BaseAdapter {
    public interface Listener { void select(RadioStation s); void favorite(RadioStation s); }
    private final Context context; private final List<RadioStation> data; private final Listener listener;
    private final ExecutorService imagePool=Executors.newFixedThreadPool(3);
    private final Map<String,Bitmap> cache=new ConcurrentHashMap<>();
    private String playingUrl="";
    public void setPlayingStation(RadioStation station){ playingUrl=station==null?"":(station.url==null?"":station.url.trim()); notifyDataSetChanged(); }
    public StationAdapter(Context c,List<RadioStation> d,Listener l){context=c;data=d;listener=l;}
    @Override public int getCount(){return data.size();}
    @Override public Object getItem(int p){return data.get(p);}
    @Override public long getItemId(int p){return p;}
    @Override public View getView(int p, View convert, ViewGroup parent){
        RadioStation s=data.get(p);
        LinearLayout row=new LinearLayout(context); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(4,1,2,1);
        boolean isPlaying=!playingUrl.isEmpty() && s.url!=null && playingUrl.equalsIgnoreCase(s.url.trim());
        android.graphics.drawable.GradientDrawable rowBg=new android.graphics.drawable.GradientDrawable();
        rowBg.setColor(isPlaying?Color.rgb(255,211,79):Color.rgb(255,245,170));
        rowBg.setCornerRadius(5f);
        if(isPlaying) rowBg.setStroke(3,Color.rgb(190,120,0));
        else rowBg.setStroke(1,Color.rgb(225,195,95));
        row.setBackground(rowBg);
        ImageView icon=new ImageView(context); icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE); icon.setImageResource(com.fast.radio.R.drawable.ic_fast_radio);
        row.addView(icon,new LinearLayout.LayoutParams(26,26));
        TextView t=new TextView(context); t.setText(s.toString()); t.setTextColor(s.favorite?Color.rgb(125,72,28):Color.rgb(16,42,67)); t.setTextSize(14); t.setTypeface(null,isPlaying?android.graphics.Typeface.BOLD:android.graphics.Typeface.NORMAL); t.setGravity(Gravity.CENTER_VERTICAL); row.addView(t,new LinearLayout.LayoutParams(0,29,1));
        Button open=new Button(context); open.setBackgroundResource(com.fast.radio.R.drawable.button_cyan_selector); open.setText("↗"); open.setTextSize(18); open.setContentDescription("Open stream in another player"); row.addView(open,new LinearLayout.LayoutParams(28,28));
        Button star=new Button(context); star.setBackgroundResource(com.fast.radio.R.drawable.button_orange_selector); star.setSelected(s.favorite); star.setText(s.favorite?"★":"☆"); star.setTextSize(18); star.setTextColor(Color.rgb(80,190,255)); row.addView(star,new LinearLayout.LayoutParams(28,28));
        String key=s.favicon==null?"":s.favicon.trim();
        if(!key.isEmpty()){
            Bitmap b=cache.get(key); if(b!=null) icon.setImageBitmap(b); else { final int pos=p; imagePool.execute(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(key).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(7000);c.setInstanceFollowRedirects(true);c.setRequestProperty("User-Agent","Fast Radio/3.9");InputStream in=c.getInputStream();Bitmap bm=BitmapFactory.decodeStream(in);in.close();c.disconnect();if(bm!=null){cache.put(key,bm);((android.app.Activity)context).runOnUiThread(this::notifyDataSetChanged);}}catch(Exception ignored){}}); }
        }
        row.setOnClickListener(v->listener.select(s));
        open.setOnClickListener(v->{ v.setSelected(true);
            if(s.url==null || s.url.trim().isEmpty()) return;
            try {
                Intent i=new Intent(Intent.ACTION_VIEW, Uri.parse(s.url.trim()));
                i.setType("audio/*");
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(Intent.createChooser(i, "پخش با..."));
            } catch(Exception ignored) {}
        });
        star.setOnClickListener(v->{listener.favorite(s); v.setSelected(s.favorite); notifyDataSetChanged();});
        return row;
    }
}
