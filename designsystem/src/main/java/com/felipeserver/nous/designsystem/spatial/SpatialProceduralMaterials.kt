package com.felipeserver.nous.designsystem.spatial

import android.annotation.TargetApi
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.felipeserver.nous.designsystem.foundation.NousGeneratedTokens
import kotlin.math.max
import kotlin.math.min

/** Experimental procedural rendering for opaque materials, shared by Spatial surfaces
 * and the recording catalogue. Parameters refer to Figma material finishes.
 * Callers must ensure hardware acceleration. Returns null on unsupported devices or
 * shader creation failure; callers keep their opaque/cached fallback.
 */
object SpatialProceduralMaterials {
    fun create(material: SpatialMaterial, finish: String, dark: Boolean, pigment: Color,
        foreground: Color, secondary: Color, density: Float, widthDp: Float, heightDp: Float): Shader? {
        if (Build.VERSION.SDK_INT < 33 || !density.isFinite() || density<=0f ||
            widthDp<=0f || heightDp<=0f || !widthDp.isFinite() || !heightDp.isFinite()) return null
        val kind=when(material){
            SpatialMaterial.Paper->0f
            SpatialMaterial.Porcelain->1f
            SpatialMaterial.Graphite->2f
            SpatialMaterial.Mineral->3f
            else->return null
        }
        val parameters=when(material){
            SpatialMaterial.Paper->when(finish){
                "FineGrain"->floatArrayOf(
                    NousGeneratedTokens.spatialProceduralPaperFineGrainGrain,
                    NousGeneratedTokens.spatialProceduralPaperFineGrainFiber,
                    NousGeneratedTokens.spatialProceduralPaperFineGrainRelief,
                    NousGeneratedTokens.spatialProceduralPaperFineGrainLaid)
                "Fiber"->floatArrayOf(
                    NousGeneratedTokens.spatialProceduralPaperFiberGrain,
                    NousGeneratedTokens.spatialProceduralPaperFiberFiber,
                    NousGeneratedTokens.spatialProceduralPaperFiberRelief,
                    NousGeneratedTokens.spatialProceduralPaperFiberLaid)
                "Laid"->floatArrayOf(
                    NousGeneratedTokens.spatialProceduralPaperLaidGrain,
                    NousGeneratedTokens.spatialProceduralPaperLaidFiber,
                    NousGeneratedTokens.spatialProceduralPaperLaidRelief,
                    NousGeneratedTokens.spatialProceduralPaperLaidLaid)
                "Pressed"->floatArrayOf(
                    NousGeneratedTokens.spatialProceduralPaperPressedGrain,
                    NousGeneratedTokens.spatialProceduralPaperPressedFiber,
                    NousGeneratedTokens.spatialProceduralPaperPressedRelief,
                    NousGeneratedTokens.spatialProceduralPaperPressedLaid)
                else->floatArrayOf(
                    NousGeneratedTokens.spatialProceduralPaperSmoothGrain,
                    NousGeneratedTokens.spatialProceduralPaperSmoothFiber,
                    NousGeneratedTokens.spatialProceduralPaperSmoothRelief,
                    NousGeneratedTokens.spatialProceduralPaperSmoothLaid)
            }
            else->floatArrayOf(0f,0f,0f,0f)
        }
        val rough=when(finish){
            "Matte"->NousGeneratedTokens.spatialProceduralPorcelainMatteRoughness
            "Glazed"->NousGeneratedTokens.spatialProceduralPorcelainGlazedRoughness
            else->NousGeneratedTokens.spatialProceduralPorcelainSatinRoughness
        }
        val high=when(material){
            SpatialMaterial.Porcelain->(when(finish){
                "Matte"->NousGeneratedTokens.spatialProceduralPorcelainMatteHighlight
                "Glazed"->NousGeneratedTokens.spatialProceduralPorcelainGlazedHighlight
                else->NousGeneratedTokens.spatialProceduralPorcelainSatinHighlight
            })*(if(dark)NousGeneratedTokens.spatialProceduralPorcelainDarkHighlightScale else 1f)
            SpatialMaterial.Graphite->NousGeneratedTokens.spatialProceduralGraphiteHighlight
            SpatialMaterial.Mineral->if(dark)NousGeneratedTokens.spatialProceduralMineralDarkHighlight else NousGeneratedTokens.spatialProceduralMineralLightHighlight
            else->0f
        }
        val low=when(material){
            SpatialMaterial.Porcelain->if(dark)NousGeneratedTokens.spatialProceduralPorcelainDarkShadow else NousGeneratedTokens.spatialProceduralPorcelainLightShadow
            SpatialMaterial.Graphite->NousGeneratedTokens.spatialProceduralGraphiteShadow
            SpatialMaterial.Mineral->if(dark)NousGeneratedTokens.spatialProceduralMineralDarkShadow else NousGeneratedTokens.spatialProceduralMineralLightShadow
            else->0f
        }
        val black=safeAlpha(pigment,foreground,secondary,false)/255f
        val white=safeAlpha(pigment,foreground,secondary,true)/255f
        return runCatching { Api33.make(pigment, widthDp,heightDp,density,kind,parameters,
            rough,if(dark)1f else 0f,high,low,black,white) }.getOrNull()
    }

    /** Source-over sRGB reference bound, not a measurement of hardware pixels. */
    internal fun safeAlpha(base:Color, title:Color, caption:Color, white:Boolean):Int {
        val v=if(white)1f else 0f
        // The foregrounds do not change during the alpha search.
        val titleLuminance=title.luminance()
        val captionLuminance=caption.luminance()
        fun ratio(x:Float,y:Float):Float =
            (max(x,y)+.05f)/(min(x,y)+.05f)
        var safe=0
        for(a in 0..255){
            val f=a/255f
            val c=Color(base.red*(1-f)+v*f,base.green*(1-f)+v*f,base.blue*(1-f)+v*f)
            val luminance=c.luminance()
            if(min(ratio(titleLuminance,luminance),ratio(captionLuminance,luminance))<4.55f)break
            safe=a
        }
        return safe
    }

    @TargetApi(33)
    private object Api33 {
        fun make(pigment:Color,width:Float,height:Float,density:Float,kind:Float,preset:FloatArray,
            rough:Float,dark:Float,high:Float,low:Float,black:Float,white:Float):Shader =
            RuntimeShader(PROGRAM).apply {
                setColorUniform("pigment",pigment.toArgb())
                setFloatUniform("extent",width,height)
                setFloatUniform("pixelDensity",density.coerceAtLeast(.5f))
                setFloatUniform("kind",kind)
                setFloatUniform("preset",preset)
                setFloatUniform("finish",rough,dark,high,low)
                setFloatUniform("safe",black,white)
            }
    }

    private val PROGRAM = """
        layout(color) uniform half4 pigment;
        uniform float2 extent;
        uniform float pixelDensity;
        uniform float kind;
        uniform float4 preset;
        uniform float4 finish;
        uniform float2 safe;

        // Stable, arithmetic hash; bounded coordinates avoid precision loss on mobile.
        float hash2(float2 p) {
            p = fract(p * float2(0.1031, 0.11369));
            p += dot(p, p.yx + float2(19.19, 19.19));
            return fract((p.x + p.y) * p.x);
        }
        // Value and analytic spatial derivatives of cubic interpolated lattice noise.
        float3 field(float2 p) {
            float2 i = floor(p);
            float2 f = fract(p);
            float2 u = f*f*(3.0-2.0*f);
            float2 d = 6.0*f*(1.0-f);
            float a = hash2(i);
            float b = hash2(i+float2(1.0,0.0));
            float c = hash2(i+float2(0.0,1.0));
            float e = hash2(i+float2(1.0,1.0));
            return float3(mix(mix(a,b,u.x),mix(c,e,u.x),u.y)-0.5,
              d.x*mix(b-a,e-c,u.y),d.y*mix(c-a,e-b,u.x));
        }
        float band(float frequency) {
            return 1.0-smoothstep(0.32,0.5,frequency/pixelDensity);
        }
        float grain(float2 p, float f) {
            return band(f)*field(p*f).x;
        }
        float paper(float2 p) {
            float density = .55*grain(p,.025)+.30*grain(p,.05)+.15*grain(p,.10);
            float grit = .30*grain(p,.15)+.30*grain(p,.30)+.25*grain(p,.60)+.15*grain(p,.90);
            float3 a=field(p*.0625);
            float3 b=field(float2(p.x+p.y,p.y-p.x)*.10625);
            float3 c=field(float2(p.y,-p.x)*.18125);
            float3 d=field(float2(2.0*p.x+p.y,2.0*p.y-p.x)*.30625);
            float3 e=field(float2(p.x-p.y,p.x+p.y)*.51875);
            float2 g=.26*a.yz*band(.0625)
                +.24*float2(b.y-b.z,b.y+b.z)*band(.15)
                +.20*float2(-c.z,c.y)*band(.18125)
                +.17*float2(2.0*d.y-d.z,d.y+2.0*d.z)*band(.69)
                +.13*float2(e.y+e.z,-e.y+e.z)*band(.734);
            float fibre=min(1.0,length(g))-.28;
            // A second thin, smoothly warped ridge field gives Fiber its own visual signature.
            float warped=field(p*float2(.10,.52)+float2(0.0,3.0*field(p*.047).x)).x;
            float strands=(1.0-smoothstep(.035,.17,abs(warped)))-.25;
            float2 slopes=.45*field(p*.075).yz+.33*field(p*.15).yz+.22*field(p*.30).yz;
            float relief=dot(slopes,float2(-.342,-.94));
            float laid=sin(6.2831853*p.y/5.0+.35*sin(6.2831853*p.x/40.0))*band(.20);
            return mix(.075,.10,finish.y)*(.42*density+1.65*preset.x*grit
                -preset.y*(.86*fibre+.38*strands)+1.20*preset.z*relief+.42*preset.w*laid);
        }
        float porcelain(float2 p) {
            float y=clamp(p.y/max(extent.y,1.0),0.0,1.0);
            float x=clamp(p.x/max(extent.x,1.0),0.0,1.0);
            float3 body=field(p*.28);
            float grit=band(.55)*field(p*.55).x;
            float rough=finish.x;
            // Body and glaze are separate: broad diffuse response versus a narrow
            // specular lobe whose exponent depends on the finish.
            float glazeDistance=abs(y-.13+.055*sin(x*3.14159)+body.y*.018*rough);
            float lobe=exp(-glazeDistance*glazeDistance/max(.002,rough*rough*.24));
            float glaze=finish.z*(.45+.55*(1.0-rough))*lobe;
            float rim=exp(-y*36.0)*finish.z*.28;
            return body.x*.032*rough+grit*.035*rough+glaze+rim-finish.w*y*y;
        }
        float graphite(float2 p) {
            float y=clamp(p.y/max(extent.y,1.0),0.0,1.0);
            float2 q=float2(p.x+.18*p.y,p.y);
            float lamella=field(q*float2(.095,.52)).x*band(.52);
            float3 planes=field(q*float2(.038,.19));
            float t=(y-.25)*3.3;
            float sheen=exp(-t*t)*.045;
            return .13*lamella+.048*planes.x+.022*planes.z+sheen-finish.w*y*y;
        }
        float mineral(float2 p) {
            float2 q=p+float2(field(p*.045).x,field(p*.055+float2(12.0,9.0)).x)*9.0;
            float2 cell=floor(q*.18);
            float2 f=fract(q*.18);
            float nearest=3.0,second=3.0;
            float pigmentCell=0.0;
            for(int j=-1;j<=1;j++){
                for(int i=-1;i<=1;i++){
                    float2 off=float2(float(i),float(j));
                    float2 seed=cell+off;
                    float2 v=off+float2(hash2(seed),hash2(seed+float2(17.0,29.0)))-f;
                    float dist=dot(v,v);
                    if(dist<nearest){second=nearest;nearest=dist;pigmentCell=hash2(seed+float2(8.0,4.0));}
                    else {second=min(second,dist);}
                }
            }
            float seam=1.0-smoothstep(.018,.14,second-nearest);
            float sediment=field(q*.035).x;
            float fine=grain(p,.57);
            return .055*(pigmentCell-.5)-.018*seam+.035*sediment+.045*fine;
        }
        half4 main(float2 coord) {
            float2 p=coord/max(pixelDensity,.5);
            float a=0.0;
            if(kind<.5) a=paper(p);
            else if(kind<1.5) a=porcelain(p);
            else if(kind<2.5) a=graphite(p);
            else a=mineral(p);
            // Keep the contrast limit in the same sRGB source-over model as the CPU reference.
            a=clamp(a,-safe.x,safe.y);
            float3 rgb=mix(float3(pigment.rgb),float3(a>=0.0?1.0:0.0),abs(a));
            return half4(half3(rgb),1.0);
        }
    """.trimIndent()
}
