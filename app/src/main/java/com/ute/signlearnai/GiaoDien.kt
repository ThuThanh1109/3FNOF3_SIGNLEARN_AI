package com.ute.signlearnai

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView

/** Thư viện giao diện Kotlin native, hỗ trợ font scaling và màn hình nhỏ. */
object GiaoDien {
    val navy = Color.rgb(43, 69, 154)
    val midnight = Color.rgb(23, 34, 82)
    val teal = Color.rgb(0, 117, 108)
    val ink = Color.rgb(23, 40, 69)
    val muted = Color.rgb(81, 99, 123)
    val bg = Color.rgb(244, 247, 252)
    val pale = Color.rgb(235, 241, 254)
    val mint = Color.rgb(226, 246, 241)
    val border = Color.rgb(227, 233, 240)
    val red = Color.rgb(188, 36, 58)
    val rose = Color.rgb(255, 236, 241)
    val amber = Color.rgb(252, 239, 218)
    val white = Color.WHITE

    fun dp(c: Context, n: Int): Int = (n * c.resources.displayMetrics.density + .5f).toInt()
    fun shape(c: Context, fill:Int, radius:Int=16, stroke:Int?=null): GradientDrawable = GradientDrawable().apply {
        cornerRadius=dp(c,radius).toFloat();setColor(fill)
        if(stroke!=null) setStroke(dp(c,1),stroke)
    }
    fun gradient(c: Context, radius:Int=22) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,intArrayOf(midnight,navy,Color.rgb(25,112,144))
    ).apply {cornerRadius=dp(c,radius).toFloat()}
    fun col(c:Context,padding:Int=0)=LinearLayout(c).apply{
        orientation=LinearLayout.VERTICAL
        setPadding(dp(c,padding),dp(c,padding),dp(c,padding),dp(c,padding))
    }
    fun row(c:Context)=LinearLayout(c).apply {orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
    fun text(c:Context,content:String,sp:Float=15f,color:Int=ink,bold:Boolean=false)=TextView(c).apply{
        this.text=content;this.textSize=sp;setTextColor(color)
        includeFontPadding=true
        setLineSpacing(dp(c,2).toFloat(),1f)
        if(bold)setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL),Typeface.NORMAL)
        breakStrategy=android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY
    }
    fun add(col:LinearLayout,v:View,top:Int=0,bottom:Int=0) {
        col.addView(v,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,v.layoutParams?.height?.takeIf{it>0} ?: ViewGroup.LayoutParams.WRAP_CONTENT).apply{
            topMargin=dp(col.context,top);bottomMargin=dp(col.context,bottom)
        })
    }
    fun gap(col:LinearLayout,h:Int) { col.addView(View(col.context),LinearLayout.LayoutParams(1,dp(col.context,h))) }
    fun weighted(row:LinearLayout,v:View,space:Int=0,weight:Float=1f) {
        row.addView(v,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,weight).apply{marginEnd=dp(row.context,space)})
    }
    fun card(c:Context,fill:Int=white,padding:Int=15,stroke:Int?=border,radius:Int=17)=col(c,padding).apply{
        background=shape(c,fill,radius,stroke)
        if(fill==white)elevation=dp(c,1).toFloat()
    }
    fun pill(c:Context,t:String,fill:Int=mint,inkColor:Int=teal)=text(c,t,11f,inkColor,true).apply{
        gravity=Gravity.CENTER
        background=shape(c,fill,28)
        setPadding(dp(c,11),dp(c,7),dp(c,11),dp(c,7))
    }
    fun button(c:Context,title:String,filled:Boolean=true,onClick:()->Unit)=text(c,title,14f,if(filled)white else navy,true).apply{
        minHeight=dp(c,48)
        gravity=Gravity.CENTER
        background=ripple(c,if(filled)navy else pale,15)
        setPadding(dp(c,13),dp(c,11),dp(c,13),dp(c,11))
        isClickable=true;isFocusable=true
        setOnClickListener{onClick()}
    }
    fun ripple(c:Context,fill:Int,radius:Int=15,stroke:Int?=null)=android.graphics.drawable.RippleDrawable(
        ColorStateList.valueOf(0x223B62AA),shape(c,fill,radius,stroke),shape(c,white,radius))
    fun outline(c:Context,title:String,onClick:()->Unit)=button(c,title,false,onClick)
    fun input(c:Context,hintText:String,multiline:Boolean=false)=EditText(c).apply{
        hint=hintText;textSize=14f;setTextColor(ink);setHintTextColor(muted)
        background=shape(c,white,13,border)
        setPadding(dp(c,13),dp(c,12),dp(c,13),dp(c,12))
        if(multiline){minLines=3;gravity=Gravity.TOP;inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE}
        else setSingleLine(true)
    }
    fun title(c:Context,heading:String,subtitle:String=""):LinearLayout=col(c).apply{
        add(this,text(c,heading,23f,ink,true))
        if(subtitle.isNotBlank())add(this,text(c,subtitle,13f,muted),8)
    }
    fun section(c:Context,t:String,action:String="",click:(()->Unit)?=null):LinearLayout=col(c).apply{
        val r=row(c)
        weighted(r,text(c,t,18f,ink,true),8)
        if(action.isNotBlank() && click!=null)r.addView(text(c,action,12f,teal,true).apply{
            setPadding(dp(c,5),dp(c,8),0,dp(c,8));setOnClickListener{click()}
        })
        add(this,r)
    }
    fun feature(c:Context,title:String,desc:String,icon:String,fill:Int=white,onClick:()->Unit):LinearLayout {
        val card=card(c,fill,15)
        val row=row(c)
        val tile=text(c,icon,24f,navy,true).apply{
            gravity=Gravity.CENTER;background=shape(c,if(fill==white)pale else white,13)
        }
        row.addView(tile,LinearLayout.LayoutParams(dp(c,52),dp(c,52)).apply{marginEnd=dp(c,13)})
        val texts=col(c)
        add(texts,text(c,title,15.5f,ink,true))
        if(desc.isNotBlank())add(texts,text(c,desc,12f,muted),4)
        row.addView(texts,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        row.addView(text(c,"›",24f,muted))
        add(card,row)
        card.background=ripple(c,fill,17,border);card.isClickable=true;card.isFocusable=true;card.setOnClickListener{onClick()}
        return card
    }
    fun progress(c:Context,value:Int,maxValue:Int=100) = ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal).apply{
        this.max=maxValue.coerceAtLeast(1);this.progress=value.coerceIn(0,this.max)
        progressTintList=ColorStateList.valueOf(teal)
        progressBackgroundTintList=ColorStateList.valueOf(border)
    }
    fun image(c:Context,id:Int,heightDp:Int=190):ImageView=ImageView(c).apply{
        setImageResource(id)
        scaleType=ImageView.ScaleType.CENTER_CROP
        background=shape(c,pale,16)
        clipToOutline=true
        layoutParams=LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(c,heightDp))
        contentDescription="Minh họa ký hiệu"
    }
    fun blueHero(c:Context,title:String,desc:String,buttonText:String,onClick:()->Unit):LinearLayout =
        card(c,navy,18,null,20).apply{
            background=gradient(c)
            add(this,pill(c,"✦  NGÔN NGỮ KÝ HIỆU",Color.rgb(52,79,147),white))
            add(this,text(c,title,24f,white,true),15)
            add(this,text(c,desc,13.5f,Color.rgb(220,231,249)),8,16)
            add(this,button(c,buttonText,false,onClick).apply{
                background=shape(c,white,12)
            })
        }
    fun stat(c:Context,number:String,label:String):LinearLayout=card(c).apply{
        add(this,text(c,number,25f,navy,true))
        add(this,text(c,label,12f,muted),5)
    }
    fun spaceBottomNav(c:Context,items:List<Triple<String,String,String>>,selected:String,select:(String)->Unit):LinearLayout {
        val nav=row(c).apply{
            setPadding(dp(c,5),dp(c,7),dp(c,5),dp(c,10))
            setBackgroundColor(white)
        }
        items.forEach{ (id,icon,label)->
            val active=id==selected
            val slot=col(c,0).apply {gravity=Gravity.CENTER}
            val iconId=when(icon){"⌂"->R.drawable.nav_home;"⌕"->R.drawable.nav_search;"◎"->R.drawable.nav_camera;"▥"->R.drawable.nav_chart;"♙"->R.drawable.nav_person;"▦"->R.drawable.nav_grid;"✓"->R.drawable.nav_check;else->R.drawable.nav_book}
            val tile=ImageView(c).apply{
                setImageResource(iconId);setColorFilter(if(active)teal else muted)
                if(active)background=shape(c,mint,14)
                setPadding(dp(c,13),dp(c,5),dp(c,13),dp(c,5))
                scaleType=ImageView.ScaleType.FIT_CENTER;importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            slot.addView(tile,LinearLayout.LayoutParams(dp(c,52),dp(c,34)))
            add(slot,text(c,label,10f,if(active)teal else muted,active).apply{gravity=Gravity.CENTER},3)
            slot.contentDescription=label;slot.isSelected=active;slot.isFocusable=true
            slot.minimumHeight=dp(c,60);slot.background=ripple(c,white,12)
            slot.setOnClickListener{select(id)}
            nav.addView(slot,LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        }
        nav.elevation=dp(c,5).toFloat()
        return nav
    }
    fun screenRoot(c:Context):Triple<LinearLayout,LinearLayout,LinearLayout> {
        val root=col(c).apply {setBackgroundColor(bg);fitsSystemWindows=true}
        val sc=ScrollView(c).apply {clipToPadding=false;isFillViewport=true}
        val content=col(c,20)
        sc.addView(content)
        root.addView(sc,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f))
        val footer=col(c)
        add(root,footer)
        return Triple(root,content,footer)
    }
}
