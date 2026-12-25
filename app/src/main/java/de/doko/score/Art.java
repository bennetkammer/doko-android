package de.doko.score;

import android.content.Context;
import android.graphics.*;
import android.view.View;

import java.util.Random;

/** The table illustration and pictograms are scalable drawings in local coordinates. */
final class Art extends View {
    enum Shape {
        TABLE, FAN, BRAND, BOOK, HELP, BACK, NEXT, DOWN, ADD, MINUS, CLOSE, CHECK, EDIT, PEOPLE,
        BENCH, MORE, TROPHY, UNDO, TRASH, FLAG, CARDS
    }

    private static final int CREAM = 0xfff8f7f1, CARD = 0xfffffcf0, GOLD = 0xffffbc50,
            INK = 0xff102f2c, TEAL = 0xff087460, RED = 0xffe95338, FELT = 0xff084d40;
    private final Shape shape;
    private final int tint;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Path path = new Path();
    private Canvas c;

    public Art(Context context) {
        this(context, Shape.BRAND, CARD);
    }

    Art(Context context, Shape shape, int tint) {
        super(context);
        this.shape = shape;
        this.tint = tint;
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    private Paint fill(int color) {
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    private Paint pen(int color, float width) {
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(width);
        return p;
    }

    private void dot(float x, float y, float r, int color) {
        c.drawCircle(x,y,r,fill(color));
    }

    private void lines(int color, float width, float... xy) {
        path.reset();
        path.moveTo(xy[0],xy[1]);
        for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i],xy[i+1]);
        if (width == 0) path.close();
        c.drawPath(path, width == 0 ? fill(color) : pen(color,width));
    }

    private void mark(String text, float x, float y, float size, int color) {
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-black",Typeface.NORMAL));
        p.setTextSize(size);
        c.drawText(text,x,y,fill(color));
    }

    @Override protected void onDraw(Canvas canvas) {
        c = canvas;
        c.save();
        if (shape == Shape.TABLE) table();
        else if (shape == Shape.FAN) {
            float scale = Math.min(getWidth()/320f, getHeight()/172f);
            c.translate(getWidth()*.5f,getHeight()+scale*20);
            c.scale(scale,scale);
            sparkle(-122,-151,12,GOLD);
            sparkle(107,-156,8,GOLD);
            card(-71,-59,-21,0);
            card(71,-59,21,1);
            card(0,-89,-2,2);
        }
        else {
            float scale = Math.min(getWidth()-getPaddingLeft()-getPaddingRight(), getHeight()-getPaddingTop()-getPaddingBottom()) / 24f;
            c.translate(getWidth() / 2f, getHeight() / 2f);
            c.scale(scale,scale);
            c.translate(-12,-12);
            icon();
        }
        c.restore();
        c = null;
    }

    private void club(float x, float y, float r, int color) {
        dot(x,y-r*.56f,r*.54f,color);
        dot(x-r*.48f,y+r*.18f,r*.54f,color);
        dot(x+r*.48f,y+r*.18f,r*.54f,color);
        lines(color,0,x,y-r*.55f,x-r*.12f,y+r*.55f,x-r*.43f,y+r,x+r*.43f,y+r,x+r*.12f,y+r*.55f);
    }

    private void heart(float x, float y, float r, int color) {
        c.save();
        c.translate(x,y);
        c.scale(r,r);
        path.reset();
        path.moveTo(0,1);
        path.cubicTo(-.08f,.75f,-1,.27f,-1,-.32f);
        path.cubicTo(-1,-1.03f,-.35f,-1.08f,0,-.55f);
        path.cubicTo(.35f,-1.08f,1,-1.03f,1,-.32f);
        path.cubicTo(1,.27f,.08f,.75f,0,1);
        c.drawPath(path,fill(color));
        c.restore();
    }

    private void diamond(float x, float y, float r, int color) {
        lines(color,0,x,y-r*1.25f,x+r*.83f,y,x,y+r*1.25f,x-r*.83f,y);
    }

    private void sparkle(float x, float y, float r, int color) {
        lines(color,0,x,y-r,x+.22f*r,y-.25f*r,x+.8f*r,y,x+.22f*r,y+.25f*r,
                x,y+r,x-.22f*r,y+.25f*r,x-.8f*r,y,x-.22f*r,y-.25f*r);
    }

    private void table() {
        int w = getWidth(), h = getHeight();
        c.drawColor(FELT);
        float scale = Math.min(w/375f,h/254f);
        c.translate(w*.5f, h);
        c.scale(scale,scale);
        p.setShader(new RadialGradient(0,-100,205,0xff12826b,FELT,Shader.TileMode.CLAMP));
        c.drawCircle(0,-100,206,fill(0xffffffff));
        p.setShader(null);
        for (int i=0; i<10; i++) {
            c.drawCircle(-266,-115,123+i*5,pen(0x148cd8af,.72f));
            c.drawCircle(266,-68,112+i*5,pen(0x148cd8af,.72f));
        }
        Random rng = new Random(7);
        for (int i=0; i<2900; i++) dot(rng.nextFloat()*440-220,-rng.nextFloat()*208,.52f,0x0affffff);

        sparkle(-122,-151,9,GOLD);
        sparkle(-105,-161,3.8f,CARD);
        sparkle(114,-166,7,GOLD);
        sparkle(147,-96,6,CARD);
        sparkle(-151,-74,5,CARD);
        dot(-71,-181,2.4f,0xff5eb59b);
        dot(131,-132,2.5f,0xff5eb59b);
        dot(100,-182,2,0xff5eb59b);
        c.save();
        c.rotate(-14,-152,-118);
        club(-152,-118,8,0xff298871);
        c.restore();
        diamond(163,-58,7,0xff27957b);
        diamond(-132,-36,5,GOLD);
        heart(147,-151,5,0xff419783);

        card(-71,-59,-21,0);
        card(71,-59,21,1);
        card(0,-89,-2,2);
        // Slightly raised edge of the score sheet.
        path.reset();
        float half = w/(2*scale);
        path.moveTo(-half,0);
        path.quadTo(0,-54,half,0);
        path.close();
        c.drawPath(path,fill(CREAM));
    }

    private void card(float x, float y, float angle, int kind) {
        c.save();
        c.translate(x,y);
        c.rotate(angle);
        c.translate(-56,-86);
        for (int i=7; i>=1; i--) {
            c.drawRoundRect(-i,2-i,112+i,174+i,10+i,10+i,fill(0x0e002c23));
        }
        c.drawRoundRect(0,0,112,172,10,10,fill(CARD));
        c.drawRoundRect(3,3,109,169,7,7,pen(0xffdfd9bd,.75f));
        for (int i=0; i<2; i++) {
            if (kind == 0) {
                mark("10",14,23,16,RED);
                heart(14,32,6.2f,RED);
            } else if (kind == 1) {
                mark("A",98,23,19,RED);
                diamond(98,32,5.6f,RED);
            } else {
                mark("Q",14,23,18,INK);
                club(14,33,5.7f,INK);
            }
            c.rotate(180,56,86);
        }
        if (kind == 0) {
            for (int j=0; j<2; j++) {
                for (int i=0; i<2; i++) {
                    heart(36+40*i,24,10,RED);
                    heart(36+40*i,65,10,RED);
                }
                heart(56,44,10.5f,RED);
                c.rotate(180,56,86);
            }
        } else if (kind == 1) {
            diamond(56,86,33,RED);
            diamond(56,86,28,CARD);
            diamond(56,86,25,RED);
            sparkle(56,86,11,GOLD);
            diamond(56,30,3,GOLD);
            diamond(56,142,3,GOLD);
        } else {
            c.drawRoundRect(23,9,89,163,4,4,pen(0xffdabd77,1));
            c.clipRect(24,10,88,162);
            for (int i=0; i<2; i++) {
                queen();
                c.rotate(180,56,86);
            }
        }
        c.restore();
    }

    private void queen() {
        int skin = 0xffffd6a4;
        lines(0xffffefc5,0,24,10,88,10,88,86,24,86);
        lines(TEAL,0,24,56,51,80,88,44,88,86,24,86);
        // Hair, crown and jewels
        c.drawRoundRect(37,23,77,68,16,16,fill(INK));
        dot(39,49,9,INK);
        dot(38,59,9,INK);
        dot(74,54,9,INK);
        dot(73,62,8,INK);
        lines(skin,0,45,33,67,33,67,43,71,48,67,49,66,55,62,58,57,58,
                57,64,65,68,51,78,43,66,49,62,49,53,43,53);
        path.reset();
        path.moveTo(38,34);
        path.lineTo(59,33);
        path.quadTo(57,42,45,46);
        path.lineTo(42,56);
        path.close();
        c.drawPath(path,fill(INK));
        lines(INK,1.3f,56,42,60,41,64,42);
        lines(INK,1,55,44,59,45,63,45);
        dot(61,45,1.15f,INK);
        lines(RED,0,61,52,67,51,65,54);
        dot(54,50,2.4f,0xfff9aa82);
        dot(44,49,3,GOLD);
        diamond(44,56,2.5f,CARD);
        lines(GOLD,0,39,35,34,19,46,26,54,13,63,26,74,19,69,35);
        lines(RED,1.6f,39,32,69,32);
        diamond(54,25,3,RED);
        dot(54,13.8f,1.7f,RED);
        dot(34,19,1.5f,RED);
        dot(74,19,1.5f,RED);
        sparkle(81,35,4,RED);
        sparkle(30,36,3,TEAL);
        // Cape, collar and flower
        lines(RED,0,24,86,24,65,40,59,52,73,65,61,88,71,88,86);
        lines(INK,0,31,86,39,62,52,74,65,62,82,86);
        lines(GOLD,2.6f,35,60,52,75,68,60);
        lines(CARD,1.5f,34,64,52,80,69,64);
        diamond(52,79,4,GOLD);
        for (int i=0; i<3; i++) lines(GOLD,1.5f,25+4*i,84,29+4*i,73);
        lines(TEAL,2,77,84,80,61);
        lines(0xff3bb086,0,78,78,71,70,78,72);
        for (int i=0; i<6; i++) {
            dot(80,57,3.2f,RED);
            c.rotate(60,80,62);
        }
        dot(80,62,3.6f,GOLD);
        dot(80,62,1.5f,INK);
        lines(GOLD,1.4f,24,85,88,85);
    }

    private void icon() {
        int t = tint;
        float s = 1.95f;
        switch (shape) {
            case BRAND:
            case CARDS:
                c.save();
                c.rotate(-15,8,12);
                c.drawRoundRect(2,3,15,21,2.4f,2.4f,fill(shape == Shape.BRAND ? GOLD : t));
                c.restore();
                c.rotate(10,15,12);
                c.drawRoundRect(8,3,22,22,2.8f,2.8f,fill(shape == Shape.BRAND ? CARD : CREAM));
                c.drawRoundRect(8,3,22,22,2.8f,2.8f,pen(shape == Shape.BRAND ? FELT : t,1.35f));
                club(15,12,4.2f,shape == Shape.BRAND ? FELT : t);
                break;
            case BOOK:
                c.rotate(-9,12,12);
                c.drawRoundRect(4,3,19,22,2,2,fill(0xff9ed5bc));
                c.drawRoundRect(5,2,20,21,2,2,fill(CARD));
                c.drawRoundRect(5,2,20,21,2,2,pen(t,1));
                for (int i=0;i<3;i++) {
                    lines(t,1,8+i*4,1,8+i*4,4);
                    lines(t,.8f,8,8+4*i,13,8+4*i);
                    dot(16,8+4*i,.75f,RED);
                }
                c.rotate(40,18,13);
                c.drawRoundRect(17,7,20,19,1,1,fill(GOLD));
                lines(t,0,17,18,20,18,18.5f,21);
                break;
            case HELP:
                c.drawCircle(12,12,9.3f,pen(t,s));
                path.reset();
                path.moveTo(9,9);
                path.cubicTo(10,4,18,8,13.5f,11.3f);
                path.quadTo(12,12,12,13.3f);
                c.drawPath(path,pen(t,s));
                dot(12,17,1.25f,t);
                break;
            case BACK:
                lines(t,s,10,5,3,12,10,19);
                lines(t,s,4,12,21,12);
                break;
            case NEXT: lines(t,s,9,6,15,12,9,18); break;
            case DOWN: lines(t,s,6,9,12,15,18,9); break;
            case ADD:
                lines(t,s,12,4,12,20);
                lines(t,s,4,12,20,12);
                break;
            case MINUS: lines(t,s,5,12,19,12); break;
            case CLOSE: lines(t,s,6,6,18,18); lines(t,s,6,18,18,6); break;
            case CHECK: lines(t,2.4f,4,12,10,18,20,6); break;
            case EDIT:
                lines(t,s,4,16,16,4,20,8,8,20,3,21,4,16);
                lines(t,s,13,7,17,11);
                break;
            case PEOPLE:
                c.drawCircle(9,8,3.6f,pen(t,s));
                c.drawArc(2,15,16,25,180,180,false,pen(t,s));
                c.drawArc(13,4,20,12,-76,145,false,pen(t,s));
                c.drawArc(11,15,22,25,-70,70,false,pen(t,s));
                break;
            case BENCH:
                c.drawRoundRect(3,4,21,11,1.3f,1.3f,pen(t,s));
                lines(t,s,2,15,22,15);
                for (int x : new int[]{5,19}) lines(t,s,x,11,x,20);
                break;
            case MORE: for (int i=5;i<=19;i+=7) dot(12,i,1.8f,t); break;
            case TROPHY:
                c.drawArc(3,4,21,15,0,180,false,pen(t,s));
                lines(t,s,7,4,17,4,17,10,15,14,12,16,9,14,7,10,7,4);
                lines(t,s,7,6,3,6,3,10);
                lines(t,s,17,6,21,6,21,10);
                lines(t,s,12,16,12,20);
                lines(t,s,8,21,16,21);
                break;
            case UNDO:
                lines(t,s,9,4,4,9,9,14);
                lines(t,s,5,9,15,9);
                c.drawArc(10,9,20,19,-90,180,false,pen(t,s));
                lines(t,s,15,19,7,19);
                break;
            case TRASH:
                lines(t,s,4,6,20,6);
                lines(t,s,10,3,14,3);
                lines(t,s,6,6,7,21,17,21,18,6);
                lines(t,s,10,10,10,17);
                lines(t,s,14,10,14,17);
                break;
            case FLAG: lines(t,s,5,21,5,4,12,3,19,6,19,15,12,12,5,13); break;
        }
    }
}
