package com.lifecanvas.android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.WindowInsets;
import java.util.ArrayList;
import java.util.Locale;

/** Native task-specific preparation screens. No external action is executed here. */
public final class ScreenCatalogActivity extends Activity {
    static final String[][] SCREENS = {
        {"1","Today dashboard","today","Plan your day","Top priority","Available time","City"},
        {"2","AI concierge","assistant","Prepare a question for your personal concierge","Question","Context","Desired outcome"},
        {"3","Concerts and festivals","events","Plan a live music outing","Artist or festival","City","Date"},
        {"4","Sports fixtures","events","Choose teams and fixtures to follow","Team","League","Preferred date"},
        {"5","Movie discovery","events","Find a film for your next movie night","Genre","Language","Viewing time"},
        {"6","TV shows","events","Build your next watchlist","Genre","Streaming preference","Episode length"},
        {"7","Music discovery","events","Explore tracks and listening moods","Artist or mood","Genre","Playlist goal"},
        {"8","Artist discovery","events","Explore artists and live performances","Artist","Genre","Region"},
        {"9","Restaurant finder","dining","Prepare a dining search","Cuisine","Neighborhood","Budget"},
        {"10","Cafe finder","dining","Find a coffee or brunch spot","Area","Ambience","Price range"},
        {"11","Dietary preferences","dining","Record dining requirements for your search","Diet","Allergies or exclusions (optional)","Cuisine"},
        {"12","Budget planner","planner","Prepare an affordable activity plan","Budget and currency","Activity types","Date range"},
        {"13","Saved plans","planner","Organize a personal activity idea","Plan title","Date","Notes"},
        {"14","Travel explorer","travel","Prepare a destination search","Destination","Dates","Travel style"},
        {"15","Trip itinerary","travel","Outline a multi-day itinerary","Destination","Number of days","Must-see places"},
        {"16","Weather planning","today","Prepare a weather-aware outing","City","Activity","Time window"},
        {"17","Books","culture","Discover your next read","Author or topic","Genre","Reading goal"},
        {"18","Art and museums","culture","Plan a cultural visit","Museum or art style","City","Date"},
        {"19","Movement and wellness","culture","Plan an outdoor or movement activity","Activity","Time available","Preferred location"},
        {"20","Interest circles","circles","Prepare an opt-in community profile","Display name","Interests","City"},
        {"21","Meetup planner","circles","Prepare a group outing proposal","Meetup idea","Possible times","Group preferences"},
        {"22","Video rooms","circles","Prepare a private group call","Room purpose","Invitees (optional)","Time"},
        {"23","Creator studio","studio","Prepare a content brief","Topic","Audience","Tone"},
        {"24","Publishing drafts","studio","Outline a post for later approval","Platform","Draft idea","Visibility"},
        {"25","Multi-agent workflows","orchestra","Prepare a goal for specialist agents","Goal","Constraints","Preferred workflow"},
        {"26","Deep research","orchestra","Prepare an evidence-driven research task","Research question","Sources to prioritize","Scope"},
        {"27","Action approvals","actions","Prepare your own review checklist before approval","Action to inspect","Risk to check","Expected result"},
        {"28","Memory preferences","memory","Prepare preferences to review in the workspace","Preference","Reason","Review notes"},
        {"29","Provider connections","connections","Plan which integrations to configure","Provider","Required capability","Setup notes"},
        {"30","Developer console","developer","Prepare an investigation of agent behavior","Run identifier (optional)","Metric","Question"}
    };
    private final int ink=Color.parseColor("#26382B"), bg=Color.parseColor("#FFF8E8"), accent=Color.parseColor("#316348");
    private LinearLayout body;
    private ScrollView scroll;
    private SharedPreferences drafts;
    private int current=-1;
    private TextView title;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        drafts=getSharedPreferences("native_task_drafts",MODE_PRIVATE);
        scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        body.setBackgroundColor(bg); scroll.setBackgroundColor(bg);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        setContentView(scroll);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            if(android.os.Build.VERSION.SDK_INT>=30){
                android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
                v.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            }else v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets;
        });
        if(state!=null && state.getInt("screen",-1)>=0 && state.getInt("screen",-1)<SCREENS.length)showScreen(state.getInt("screen"));else showCatalog();
    }
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putInt("screen",current);}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(ink);t.setTextSize(size);t.setPadding(0,dp(6),0,dp(8));
        if(bold)t.setTypeface(null,android.graphics.Typeface.BOLD);return t;
    }
    private Button button(String label,Runnable action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));
        b.setMinHeight(dp(48));b.setOnClickListener(v->action.run());return b;
    }
    private void reset(){body.removeAllViews();body.setPadding(dp(20),dp(16),dp(20),dp(24));scroll.post(()->scroll.scrollTo(0,0));}
    void showCatalog(){
        current=-1;reset();body.addView(text("LIFECANVAS OS  /  MOBILE WORKSPACE",12,true));
        body.addView(text("Choose your next task",30,true));body.addView(text("30 native screens · private device drafts · connected workspace",15,false));
        EditText search=new EditText(this);search.setSingleLine();search.setTextColor(ink);search.setHintTextColor(ink);search.setHint("Search screens");body.addView(search);
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);body.addView(list);
        Runnable populate=()->{
            list.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
            for(int i=0;i<SCREENS.length;i++){final int index=i;String[] s=SCREENS[i];
                if(!(s[1]+" "+s[3]).toLowerCase(Locale.ROOT).contains(q))continue;
                list.addView(button(String.format(Locale.ROOT,"%02d  ·  %s",i+1,s[1]),()->showScreen(index)));
            }
            if(list.getChildCount()==0)list.addView(text("No matching screens.",16,false));
        };
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){populate.run();}public void afterTextChanged(Editable e){}});
        populate.run();body.addView(button("Back to workspace",()->finish()));
    }
    void showScreen(int index){
        if(index<0||index>=SCREENS.length)throw new IllegalArgumentException("Unknown screen");
        current=index;reset();String[] s=SCREENS[index];
        body.addView(button("‹ All screens",this::showCatalog));
        body.addView(text(String.format(Locale.ROOT,"WORKSPACE  /  %02d OF %02d",index+1,SCREENS.length),12,true));
        title=text(s[1],29,true);body.addView(title);body.addView(text(s[3],17,false));
        body.addView(text("Preparation draft — no live data or external actions. Only save non-sensitive information on this device.",13,false));
        ArrayList<EditText> fields=new ArrayList<>();
        for(int j=4;j<s.length;j++){final String key=s[0]+"."+j;
            TextView label=text(s[j],15,true);body.addView(label);
            EditText field=new EditText(this);field.setTextColor(ink);field.setHintTextColor(ink);
            field.setHint("Enter "+s[j].toLowerCase(Locale.ROOT));field.setContentDescription(s[j]);field.setMinLines(1);field.setMaxLines(4);
            field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(1500)});field.setText(drafts.getString(key,""));body.addView(field);fields.add(field);
        }
        TextView status=text("",14,false);body.addView(status);
        body.addView(button("Save private draft",()->{SharedPreferences.Editor edit=drafts.edit();for(int i=0;i<fields.size();i++)edit.putString(s[0]+"."+(i+4),fields.get(i).getText().toString());edit.apply();status.setText("Draft saved on this device. Not sent to the workspace.");}));
        body.addView(button("Clear draft",()->new AlertDialog.Builder(this).setTitle("Clear this draft?").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{
            SharedPreferences.Editor edit=drafts.edit();for(int i=0;i<fields.size();i++){edit.remove(s[0]+"."+(i+4));fields.get(i).setText("");}edit.apply();status.setText("Draft cleared.");
        }).show()));
        body.addView(button("Open connected workspace",()->{setResult(RESULT_OK,new Intent().putExtra("workspace_section",s[2]));finish();}));
        body.addView(text("Drafts are not automatically transferred. Complete the task and any required approvals in the original workspace.",13,false));
        LinearLayout nav=new LinearLayout(this);if(index>0)nav.addView(button("Previous",()->showScreen(index-1)),new LinearLayout.LayoutParams(0,-2,1));if(index+1<SCREENS.length)nav.addView(button("Next",()->showScreen(index+1)),new LinearLayout.LayoutParams(0,-2,1));body.addView(nav);
    }
    String titleForTest(){return title==null?"":title.getText().toString();}
    @Override public void onBackPressed(){if(current>=0)showCatalog();else super.onBackPressed();}
}
