package com.nous.designsystem.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.*

// MIT — Jakub Antalik / Libraries.dev, 9194b0e215390773abbc753da506b35a081ad501.
// Single-content, smooth Center port of shader.ts and model.ts. The reference
// uses preblurred Skia children; Android samples its own layer instead.
internal const val ReferenceCenterDurationMillis = 4180
private const val ReferenceWidth = 390f
internal fun referenceWaveScale(widthPx:Float,density:Float,scale:Float?):Float =
    (if(scale==null) widthPx/ReferenceWidth else density*scale).coerceAtLeast(.001f)

internal fun referenceSmooth(a: Float,b: Float,x: Float): Float {
    val t=((x-a)/(b-a)).coerceIn(0f,1f)
    return t*t*(3f-2f*t)
}
internal fun referenceBezier(x: Float,x1: Float,y1: Float,x2: Float,y2: Float): Float {
    if(x<=0f) return 0f
    if(x>=1f) return 1f
    fun part(s:Float,a:Float,c:Float):Float {
        val r=1f-s
        return 3*r*r*s*a+3*r*s*s*c+s*s*s
    }
    var lo=0f; var hi=1f
    repeat(24) {
        val s=(lo+hi)/2
        if(part(s,x1,x2)<x) lo=s else hi=s
    }
    return part((lo+hi)/2,y1,y2)
}

/** Reference center timeline. Normalized progress permits explicit duration overrides. */
internal fun referenceWaveFront(progress: Float,w: Float,h: Float,origin: Offset,strength: Float,decay:Float=1.6f): FloatArray {
    val t=progress.coerceIn(0f,1f)*4.18f
    val since=t-.25f
    val x=(since/3.43f).coerceIn(0f,1f)
    val gathered=referenceSmooth(0f,.25f,t)
    val moved=referenceBezier(x,.22f,1f,.36f,1f)
    val reach=waveExtent(w,h,origin)
    val crossed=reach+13.2f+60f
    val settling=(1f-referenceSmooth(.2f,.55f,x)).pow(decay/1.6f)
    // A point trigger is used here, rather than a second source view.
    val radius=if(since<0f) 33.6f*(1f-gathered) else (crossed+100f)*moved
    val clearStart=-205.8f
    val clearEnd=reach+205.8f+13.2f
    fun clearAt(time:Float,duration:Float)=clearStart+(clearEnd-clearStart)*
        referenceBezier(time/duration,.42f,0f,.58f,1f)
    return floatArrayOf(origin.x*w,origin.y*h,0f,radius,1f,t,
        referenceSmooth(0f,.05f,x)*settling,
        13.2f*referenceSmooth(0f,.3f,moved),w,h,
        14.4f*gathered*(1f-referenceSmooth(0f,.22f,since)),
        if(since<0f) 0f else referenceSmooth(0f,.07f,x)*settling,
        clearAt(since+.35f,2.51f),
        (.6f*strength).coerceAtMost(1f)*referenceSmooth(0f,.1f,x)*(1f-referenceSmooth(.9f,1f,t/4.18f)),
        0f,1f,0f,if(since>0f) 1f else 0f,clearAt(since+.35f-.96f,3f))
}

private fun referenceLab(r: Float,g: Float,b: Float): FloatArray {
    fun lin(v:Float)=if(v<=.04045f) v/12.92f else ((v+.055f)/1.055f).pow(2.4f)
    val rr=lin(r); val gg=lin(g); val bb=lin(b)
    val l=(.4122214708f*rr+.5363325363f*gg+.0514459929f*bb).pow(1f/3f)
    val m=(.2119034982f*rr+.6806995451f*gg+.1073969566f*bb).pow(1f/3f)
    val s=(.0883024619f*rr+.2817188376f*gg+.6299787005f*bb).pow(1f/3f)
    return floatArrayOf(.2104542553f*l+.793617785f*m-.0040720468f*s,
        1.9779984951f*l-2.428592205f*m+.4505937099f*s,
        .0259040371f*l+.7827717662f*m-.808675766f*s)
}
private fun referenceLumps(t:Float,w:Float,h:Float,corner:Float):FloatArray {
    val pulse=.6f
    val perimeter=4f*(max(w/2-corner,0f)+max(h/2-corner,0f)+.5f*PI.toFloat()*corner)
    fun hash(i:Int,a:Double,b:Double):Float {
        val v=sin(i*a+b)*43758.5453
        return (v-floor(v)).toFloat()
    }
    return FloatArray(21).also { out ->
        for(i in 0..6) {
            val a=hash(i,12.9898,1.3);val b=hash(i,78.233,4.1);val c=hash(i,39.425,2.7)
            val breath=(.25f+.3f*pulse)*sin(t*(1.1f+1.2f*a)*(1f+pulse)+i*2.4f)
            out[i*3]=perimeter*(i+.35f*a)/7+t*(-22+44*b)*(1+2*pulse)
            out[i*3+1]=perimeter/7*(.2f+.25f*c)
            out[i*3+2]=(.2f+2.6f*b)*(1+breath)
        }
    }
}

// Original Center particle generator and flight equations (model.ts).
private data class ReferenceDot(val heading:Float,val pace:Float,val drift:Float,val sway:Float,
    val swayRate:Float,val twinkleRate:Float,val phase:Float,val life:Float,val size:Float,val brightness:Float)
private val referenceDots = List(89) { index ->
    val i=index+1
    fun scatter(step:Double)=(i*step%1).toFloat()
    val small=scatter(.5497004779)
    ReferenceDot(scatter(.7548776662)*2*PI.toFloat(),.35f+.72f*sqrt(scatter(.8191725134)),
        15f+50f*scatter(.6710436067),3f+11f*scatter(.4142135624),2.5f+3.5f*scatter(.7320508076),
        8f+12f*scatter(.2360679775),scatter(.6180339887)*2*PI.toFloat(),
        3.93f*(.4f+.6f*scatter(.6457513111)),1.8f*(.55f+.45f*small*small),
        .3f+.7f*scatter(.6055512755))
}

internal fun DrawScope.drawReferenceWaveParticles(progress:Float,origin:Offset,k:Float,light:Boolean,preset:NousWavePreset) {
    val front=referenceWaveFront(progress,size.width/k,size.height/k,origin,1f)
    val flying=front[5]-.25f
    if(flying<=0f) return
    val tint=if(light) Color(0xFF0D0D0D) else Color.White
    val elegant = preset == NousWavePreset.Elegant
    for((index,dot) in referenceDots.withIndex()) {
        if(elegant && index % 5 != 0) continue
        val burning=1f-referenceSmooth(dot.life*.55f,dot.life,flying)
        val twinkle=.5f+.5f*sin(front[5]*dot.twinkleRate+dot.phase)
        val a=burning*dot.brightness*(.7f+.3f*twinkle)*(if(elegant) .45f else 1f)
        if(a<=.003f) continue
        val swaying=dot.sway*sin(dot.swayRate*flying+dot.phase)*min(flying/.25f,1f)
        val distance=(front[3]*dot.pace+dot.drift*flying)*.64f
        val dx=cos(dot.heading);val dy=sin(dot.heading)
        val point=Offset((front[0]+dx*distance-dy*swaying)*k,(front[1]+dy*distance+dx*swaying)*k)
        val radius=dot.size*k/(2f*sqrt(k/density))
        if(point.x+radius>=0 && point.x-radius<=size.width && point.y+radius>=0 && point.y-radius<=size.height)
            drawCircle(tint.copy(alpha=a.coerceIn(0f,1f)),radius,point)
    }
}

@RequiresApi(33)
internal class NousReferenceWaveShader {
    private val shader=RuntimeShader(REFERENCE_WAVE_AGSL)
    private var cachedTint: Color?=null
    private var cachedLight=false
    private var cachedProfile: NousWavePalette?=null
    private var paletteCount=4f
    private var palette=FloatArray(27)
    private var ahead=FloatArray(3)
    private var behind=FloatArray(3)
    private fun updatePalette(tint:Color,light:Boolean,profile:NousWavePalette) {
        if(cachedTint==tint && cachedLight==light && cachedProfile==profile) return
        cachedTint=tint; cachedLight=light; cachedProfile=profile
        if(profile==NousWavePalette.ReferenceGreen) {
            val rgb=if(light) intArrayOf(53,186,0,40,160,60,0,196,110,90,210,40,0,150,70,60,200,120,70,180,20)
                else intArrayOf(53,186,0,140,235,90,0,196,110,190,250,130,40,160,60,110,225,160,90,210,40)
            for(i in 0..6) referenceLab(rgb[3*i]/255f,rgb[3*i+1]/255f,rgb[3*i+2]/255f).copyInto(palette,3*i)
            ahead=if(light) referenceLab(53/255f,186/255f,0f) else referenceLab(196/255f,1f,120/255f)
            behind=referenceLab(0f,150/255f,70/255f)
            paletteCount=7f
            return
        }
        paletteCount=4f
        val c=tint.convert(ColorSpaces.Srgb)
        fun lab(mix:Float,white:Boolean):FloatArray {
            val target=if(white) 1f else 0f
            fun v(x:Float)=x+(target-x)*mix
            return referenceLab(v(c.red),v(c.green),v(c.blue))
        }
        listOf(lab(0f,true),lab(if(light) .1f else .25f,true),lab(0f,true),lab(.15f,false))
            .forEachIndexed { i,v -> v.copyInto(palette,i*3) }
        ahead=lab(if(light) 0f else .45f,true); behind=lab(.3f,false)
    }
    fun effect(w:Float,h:Float,origin:Offset,progress:Float,style:NousWaveStyle,
               tint:Color,light:Boolean,cornerPx:Float,density:Float,scale:Float?,referenceUnits:Boolean,
               profile:NousWavePalette,preset:NousWavePreset):RenderEffect {
        val k=referenceWaveScale(w,density,scale)
        val width=w/k;val height=h/k
        val corner=(cornerPx/k).coerceIn(0f,min(width,height)/2)
        val strength=if(light) .6f else 1f
        val colourStrength=strength * (style.illumination/.10f).coerceIn(0f,2.5f)
        val elegant = preset == NousWavePreset.Elegant
        val f=referenceWaveFront(progress,width,height,origin,colourStrength,style.decay)
        if(elegant) {
            f[7] *= .35f // keep the advancing front coherent on a small card
            f[10] *= .12f // less gathering displacement
            f[13] *= .22f // avoid residual flood of colour around the perimeter
        }
        updatePalette(tint,light,profile)
        val unit=if(referenceUnits) 1f else density/k
        shader.setFloatUniform("uF",f)
        shader.setFloatUniform("uSize",width,height)
        shader.setFloatUniform("uK",k)
        shader.setFloatUniform("uAmplitude",style.amplitude.value*unit)
        shader.setFloatUniform("uLensWidth",style.bandWidth.value*unit)
        shader.setFloatUniform("uAberration",0f) // original center preset
        shader.setFloatUniform("uBlur",if(elegant) 0f else 10.8f*(if(light) .35f else 1f))
        shader.setFloatUniform("uBlurAhead",54f)
        shader.setFloatUniform("uBlurBehind",144f*(if(light) .5f else 1f))
        shader.setFloatUniform("uNear",7f)
        shader.setFloatUniform("uPal",palette)
        shader.setFloatUniform("uPalCount",paletteCount)
        shader.setFloatUniform("uAhead",ahead)
        shader.setFloatUniform("uBehind",behind)
        shader.setFloatUniform("uLead",if(elegant) 24f else 78f)
        shader.setFloatUniform("uTail",if(elegant) 48f else 180f)
        shader.setFloatUniform("uStrength",(.6f*colourStrength).coerceAtMost(1f))
        shader.setFloatUniform("uRimWidth",if(elegant) 5f else 14f)
        shader.setFloatUniform("uRimSoftness",205.8f)
        shader.setFloatUniform("uCorner",corner)
        shader.setFloatUniform("uUneven",if(elegant) .25f else 1f)
        shader.setFloatUniform("uPulse",if(elegant) .2f else .6f)
        shader.setFloatUniform("uHairW",1.5f/sqrt(k/density))
        shader.setFloatUniform("uHairO",(.9f*colourStrength).coerceAtMost(1f))
        shader.setFloatUniform("uHairWhite",.95f)
        shader.setFloatUniform("uLight",if(light) 1f else 0f)
        shader.setFloatUniform("uLumps",referenceLumps(f[5],width,height,corner))
        shader.setFloatUniform("uRound",1f)
        shader.setFloatUniform("uElegant",if(elegant) 1f else 0f)
        return RenderEffect.createRuntimeShaderEffect(shader,"content")
    }
}

private const val REFERENCE_WAVE_AGSL = """
uniform shader content;
uniform float uF[19];
uniform float2 uSize;
uniform float uK;
uniform float uAmplitude;
uniform float uLensWidth;
uniform float uAberration;
uniform float uBlur;
uniform float uBlurAhead;
uniform float uBlurBehind;
uniform float uNear;
uniform float3 uPal[9];
uniform float uPalCount;
uniform float3 uAhead;
uniform float3 uBehind;
uniform float uLead;
uniform float uTail;
uniform float uStrength;
uniform float uRimWidth;
uniform float uRimSoftness;
uniform float uCorner;
uniform float uUneven;
uniform float uPulse;
uniform float uHairW;
uniform float uHairO;
uniform float uHairWhite;
uniform float uLight;
uniform float3 uLumps[7];
uniform float uRound;
uniform float uElegant;
const float PI = 3.14159265;
float heldAt(float2 p) {
  if (uF[16] <= 0.0) return 1.0;
  return smoothstep(uF[16] * 0.9, uF[16] * 1.8, length(p - float2(uF[0], uF[1])));
}

// The signed distance to the front (d > 0: not reached yet), with the way out
// of it on screen (n), the point in the wave's turned frame (q), relative to
// the origin on screen (raw), and how fast the raw distance grows (g).
float fieldAt(float2 p, out float2 n, out float2 q, out float2 raw, out float g) {
  raw = p - float2(uF[0], uF[1]);
  float cs = cos(uF[14]);
  float sn = sin(uF[14]);
  q = float2(cs * raw.x + sn * raw.y, -sn * raw.x + cs * raw.y);
  float spine = uF[2];
  float radius = uF[3];
  float squash = uF[4];
  float time = uF[5];
  float swell = uF[7];
  float mx = q.x * squash;
  float2 v = float2(max(abs(mx) - spine, 0.0), q.y);
  float l = max(length(v), 1e-3);
  float2 grad = float2(v.x * sign(q.x) * squash, v.y) / l;
  g = max(length(grad), 1e-3);
  float bend;
  if (uF[15] > 0.5) {
    float a = atan(q.y, q.x);
    bend = 0.62 * sin(2.0 * a + time * 1.1) + 0.38 * sin(3.0 * a - time * 1.5 + 1.7);
  } else {
    float s = mx * 0.0058;
    bend = 0.62 * sin(s + time * 1.1) + 0.38 * sin(s * 2.1 - time * 1.5 + 1.7);
  }
  float2 nn = grad / g;
  n = float2(cs * nn.x - sn * nn.y, sn * nn.x + cs * nn.y);
  return (l - radius) / g + swell * bend;
}

// Android RenderEffect exposes only one input. Reconstruct the near/far
// blurred copies locally; bounded 9-tap Gaussian kernels approximate Skia blur.
float4 sampleAt(float2 p) {
  return float4(content.eval(clamp(p, float2(0.5), max(float2(0.5),uSize-0.5)) * uK));
}
float4 blurred(float2 p, float radius) {
  float a = radius * 0.85;
  float4 v = sampleAt(p) * 0.25;
  v += (sampleAt(p+float2(a,0.0))+sampleAt(p-float2(a,0.0))
    +sampleAt(p+float2(0.0,a))+sampleAt(p-float2(0.0,a))) * 0.125;
  v += (sampleAt(p+float2(a,a))+sampleAt(p+float2(-a,a))
    +sampleAt(p+float2(a,-a))+sampleAt(p-float2(a,a))) * 0.0625;
  return v;
}
float4 sideC(float2 s, float tn, float tf) {
  float4 col=sampleAt(s);
  if (tn > 0.001) col=mix(col,blurred(s,uNear),tn);
  if (tf > 0.001) col=mix(col,blurred(s,max(uBlur,uNear)),tf);
  return col;
}
float3 spectrum(int i) {
  if (i == 0) return float3(0.571, 0.0, 0.0);
  if (i == 1) return float3(0.343, 0.206, 0.0);
  if (i == 2) return float3(0.086, 0.588, 0.086);
  if (i == 3) return float3(0.0, 0.206, 0.343);
  return float3(0.0, 0.0, 0.571);
}

float4 lensedC(float2 s, float2 split, float tn, float tf) {
  if (dot(split, split) < 0.0625) return sideC(s, tn, tf);
  float4 o = float4(0.0);
  for (int i = 0; i < 5; i++) {
    float along = float(i) / 4.0 * 2.0 - 1.0;
    float4 c = sideC(s + split * along, tn, tf);
    o += float4(c.rgb * spectrum(i), c.a * 0.2);
  }
  return o;
}

float continuousRectSDF(float2 p, float2 halfSize, float radius) {
  float a = min(radius * 1.528665, min(halfSize.x, halfSize.y));
  float2 q = abs(p) - (halfSize - a);
  if (q.x <= 0.0 || q.y <= 0.0) return max(abs(p.x) - halfSize.x, abs(p.y) - halfSize.y);
  float n = 3.26;
  float2 u = q / a;
  float norm = pow(pow(u.x, n) + pow(u.y, n), 1.0 / n);
  float2 gg = pow(u / max(norm, 1e-4), float2(n - 1.0));
  return (norm - 1.0) * a / max(length(gg), 1e-3);
}

float edgeSDF(float2 p, float2 halfSize, float radius) {
  if (uRound < 0.5) return continuousRectSDF(p, halfSize, radius);
  float r = min(radius, min(halfSize.x, halfSize.y));
  float2 q = abs(p) - (halfSize - r);
  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

// Where a point is along the edge, clockwise from the top centre, pt; .y is
// the whole perimeter. From BorderBeamKit's borderPathCoord.
float2 perimeterAt(float2 p, float2 halfSize, float r) {
  float ex = max(halfSize.x - r, 0.0);
  float ey = max(halfSize.y - r, 0.0);
  float arc = 0.5 * PI * r;
  float P = 4.0 * (ex + ey + arc);
  float ax = abs(p.x);
  float ay = abs(p.y);
  if (ax > ex && ay > ey) {
    float2 v = p - float2(sign(p.x) * ex, sign(p.y) * ey);
    float a;
    float base;
    if (p.x >= 0.0 && p.y < 0.0) { a = atan(v.x, -v.y); base = ex; }
    else if (p.x >= 0.0) { a = atan(v.y, v.x); base = ex + arc + 2.0 * ey; }
    else if (p.y >= 0.0) { a = atan(-v.x, v.y); base = 3.0 * ex + 2.0 * arc + 2.0 * ey; }
    else { a = atan(-v.y, -v.x); base = 3.0 * ex + 3.0 * arc + 4.0 * ey; }
    return float2(base + r * clamp(a, 0.0, 0.5 * PI), P);
  }
  bool sideHit = ax > ex ? true : (ay > ey ? false : (halfSize.x - ax) < (halfSize.y - ay));
  if (sideHit) return float2(p.x >= 0.0 ? ex + arc + (p.y + ey) : 3.0 * ex + 3.0 * arc + 2.0 * ey + (ey - p.y), P);
  return float2(p.y < 0.0 ? (p.x >= 0.0 ? p.x : P + p.x) : ex + 2.0 * arc + 2.0 * ey + (ex - p.x), P);
}

// How thick the colour on the edges is at s along the perimeter, as a share
// of rimWidth: BorderBeamKit's glow, wrapped round the view.
float rimThickness(float s, float P) {
  float t = 0.08;
  for (int i = 0; i < 7; i++) {
    float ds = s - uLumps[i].x;
    ds -= P * floor(ds / P + 0.5);
    float k = ds / uLumps[i].y;
    t += uLumps[i].z * exp(-k * k);
  }
  return t / 1.0498;
}

// Interleaved gradient noise: enough to hide banding, not enough to see.
float dither(float2 p) {
  return fract(52.9829189 * fract(dot(p, float2(0.06711056, 0.00583715)))) - 0.5;
}

float3 palAt(float k) {
  float3 c = uPal[0];
  for (int i = 1; i < 9; i++) {
    if (float(i) == k) c = uPal[i];
  }
  return c;
}

// One colour from the ring of OKLab colours, mixed so neighbours never pass
// through grey.
float3 paletteAt(float u) {
  float x = fract(u) * uPalCount;
  float i = min(floor(x), uPalCount - 1.0);
  float j = i + 1.0;
  if (j >= uPalCount) j = 0.0;
  float m = fract(x);
  m = m * m * (3.0 - 2.0 * m);
  return mix(palAt(i), palAt(j), m);
}

float3 oklabToSRGB(float3 c) {
  float l = c.x + 0.3963377774 * c.y + 0.2158037573 * c.z;
  float m = c.x - 0.1055613458 * c.y - 0.0638541728 * c.z;
  float s = c.x - 0.0894841775 * c.y - 1.2914855480 * c.z;
  l = l * l * l;
  m = m * m * m;
  s = s * s * s;
  float3 lin = clamp(float3(
    4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
    -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
    -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
  ), 0.0, 1.0);
  return mix(12.92 * lin, 1.055 * pow(lin, float3(1.0 / 2.4)) - 0.055, step(float3(0.0031308), lin));
}

// The palette flowing along the front at a point, in OKLab, without its
// fringes or its white line: the colour the dust keeps.
float3 flowLab(float2 q, float d, float time) {
  bool ring = uF[15] > 0.5;
  float turn = atan(q.y, q.x);
  float along = q.x * 0.0068;
  float3 lab = paletteAt(0.62 + (ring ? turn / (2.0 * PI) : along * 0.2) + time * 0.13 + d * 0.0015 + (ring ? 0.0 : 0.05 * sin(q.y * 0.009 + time)));
  lab.yz *= 1.22;
  return lab;
}

// The front's colour at a point of its band, in OKLab: the palette flowing
// along it, the warm fringe ahead, the cool one behind and the white line
// riding just behind the front — a glow on a dark screen, a milky ring on a
// light one, so on a light surface (uLight) there is none.
float3 bandLab(float2 q, float d, float time) {
  bool ring = uF[15] > 0.5;
  float turn = atan(q.y, q.x);
  float along = q.x * 0.0068;
  float flow = 0.62 + (ring ? turn / (2.0 * PI) : along * 0.2) + time * 0.13 + d * 0.0015 + (ring ? 0.0 : 0.05 * sin(q.y * 0.009 + time));
  float3 lab = paletteAt(flow);
  float ka = (d - 30.0) / 50.0;
  float kb = (d + 84.0) / 72.0;
  float kc = (d + 8.0) / 26.0;
  lab = mix(lab, uAhead, 0.5 * exp(-ka * ka));
  lab = mix(lab, uBehind, 0.5 * exp(-kb * kb));
  lab.yz *= 1.22;
  return mix(lab, float3(0.99, 0.0, 0.0), 0.7 * (1.0 - uLight) * exp(-kc * kc));
}

// The wave's colour at p: its straight rgb, and how much of the view it
// covers in .a. core is the share of it that is the bright line riding the
// front; hairW the width of the hairline on the edge.
float4 colourAt(float2 p, float d, float2 q, float g, float held, float hairW, out float core) {
  core = 0.0;
  float time = uF[5];
  float glow = uF[11];
  float rim = uF[13];
  float2 c = p - uSize * 0.5;
  float inset = max(-edgeSDF(c, uSize * 0.5, uCorner), 0.0);
  bool nearEdge = rim > 0.0 && inset < max(uRimWidth * 2.2 * (1.0 + 1.9 * uUneven), hairW * 0.5 + 0.75);
  if (glow <= 0.0 && !nearEdge) return float4(0.0);
  bool ring = uF[15] > 0.5;
  float turn = atan(q.y, q.x);
  float along = q.x * 0.0068;
  float lobes = ring
    ? 0.5 + 0.5 * sin(2.0 * turn + time * 1.4) * cos(turn - time * 0.7 + 1.2)
    : 0.5 + 0.5 * sin(along * 1.3 + time * 1.4) * cos(along * 0.6 - time * 0.7 + 1.2);
  float bandA = 0.0;
  if (glow > 0.0 && d < uLead) {
    if (d >= 0.0) {
      float k = 1.0 - d / uLead;
      bandA = k * k * k * (k * (k * 6.0 - 15.0) + 10.0);
    } else {
      bandA = pow(1.0 - clamp(-d / (uTail * mix(0.6, 1.3, lobes)), 0.0, 1.0), 2.3);
    }
    bandA *= glow * uStrength * mix(0.6, 1.0, exp(-inset / 140.0)) * held;
  }
  float aroundA = atan(c.y / uSize.y, c.x / uSize.x);
  float rimA = 0.0;
  float hairA = 0.0;
  float shimmer = 0.5;
  if (nearEdge) {
    float2 edge = perimeterAt(c, uSize * 0.5, uCorner);
    float thickness = 1.0;
    if (uUneven > 0.0) thickness = max(1.0 + (rimThickness(edge.x, edge.y) - 1.0) * uUneven, 0.04);
    float hk = inset / (uRimWidth * thickness);
    float hug = exp(-hk * hk);
    float reached = 1.0 - smoothstep(-uLead * 0.7, uLead * 0.5, d);
    float kept = smoothstep(-uRimSoftness, uRimSoftness, d + (uF[3] - uF[12]) / g);
    shimmer = 0.5 + 0.5 * sin(time * 3.4 - edge.x / edge.y * 4.0 * PI);
    rimA = hug * reached * kept * rim * mix(1.0, 0.7 + 0.3 * shimmer, uPulse);
    if (hairW > 0.0) {
      float line = 1.0 - smoothstep(hairW * 0.5, hairW * 0.5 + 0.75 / uK, inset);
      float hairKept = smoothstep(-uRimSoftness, uRimSoftness, d + (uF[3] - uF[18]) / g);
      hairA = line * reached * hairKept * rim * uHairO
        * mix(0.5, 1.0, smoothstep(0.1, 1.5, thickness))
        * mix(1.0, 0.55 + 0.45 * shimmer, uPulse);
    }
  }
  float a = 1.0 - (1.0 - bandA) * (1.0 - rimA);
  float total = 1.0 - (1.0 - a) * (1.0 - hairA);
  if (total <= 0.0005) return float4(0.0);
  float3 lab = bandLab(q, d, time);
  float kc = (d + 8.0) / 26.0;
  float line = exp(-kc * kc);
  float3 rimLab = paletteAt(aroundA / (2.0 * PI) + time * (0.12 + 0.25 * uPulse) + inset * 0.0012);
  rimLab.yz *= 1.1;
  lab = mix(lab, rimLab, rimA / (rimA + bandA + 1e-4));
  float3 rgb = oklabToSRGB(lab);
  if (hairA > 0.0) {
    // the edge line leans to white on a dark surface, to near-black on a light one
    float3 hair = mix(oklabToSRGB(rimLab), mix(float3(1.0), float3(0.05), uLight), uHairWhite * (0.5 + 0.5 * shimmer));
    rgb = (rgb * a * (1.0 - hairA) + hair * hairA) / total;
  }
  core = line * bandA / max(total, 1e-4);
  return float4(rgb, total);
}

half4 main(float2 pos) {
  float2 p=pos/uK;
  float2 n; float2 q; float2 raw; float g;
  float d=fieldAt(p,n,q,raw,g);
  float energy=uF[6];
  float gravity=uF[10];
  float held=heldAt(p);
  float u=d/(uLensWidth*(d>0.0?0.85:1.5));
  float lift=exp(-u*u);
  float r=max(length(raw),1.0);
  float2 swollen=n*energy*uAmplitude*lift*held;
  float2 inward=raw/r;
  float2 s=p-swollen+inward*gravity*exp(-r/900.0)*held;
  float2 split=(swollen-inward*gravity*exp(-r/240.0)*held)*uAberration;
  float bu=d/(d>0.0?uBlurAhead:uBlurBehind);
  float radius=energy*uBlur*exp(-bu*bu)*held;
  float tn=clamp(radius/max(uNear,1e-3),0.0,1.0);
  tn=tn*tn*(3.0-2.0*tn);
  float tf=clamp((radius-uNear)/max(uBlur-uNear,1e-3),0.0,1.0);
  tf=tf*tf*(3.0-2.0*tf);
  float core;
  float4 cl=colourAt(p,d,q,g,held,uHairW,core);
  if (cl.a<=0.0005 && length(s-p)<0.03 && length(split)<0.03 && radius<0.03)
    return content.eval(pos);
  float4 col;
  if (uElegant > 0.5) {
    // Narrow, single optical displacement, no ghosted multi-tap text.
    float2 shift = s-p;
    float magnitude = length(shift);
    col = sampleAt(p + shift * min(1.0, 1.25/max(magnitude,0.001)));
  } else {
    col=lensedC(s,split,tn,tf);
  }
  float a=clamp(cl.a,0.0,1.0);
  return half4(col.rgb*(1.0-a)+clamp(cl.rgb,0.0,1.0)*a,col.a*(1.0-a)+a);
}
"""
