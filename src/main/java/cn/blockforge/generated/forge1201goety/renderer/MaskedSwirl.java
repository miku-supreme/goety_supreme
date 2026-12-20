package cn.blockforge.generated.goetysupreme.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 仅用于 ModelPart 的矩形面。按底图的静止 UV 裁剪，流光仍由原版纹理矩阵滚动。 */
@Mod.EventBusSubscriber(modid="goety_supreme", value=Dist.CLIENT, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class MaskedSwirl implements VertexConsumer {
    private static final Map<ResourceLocation, Mask> MASKS = new HashMap<>();
    private static final Rect[] EMPTY = new Rect[0];

    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> MASKS.clear());
    }

    static VertexConsumer wrap(VertexConsumer target, ResourceLocation base) {
        return new MaskedSwirl(target, MASKS.computeIfAbsent(base, MaskedSwirl::load));
    }

    private static Mask load(ResourceLocation base) {
        try (var input = Minecraft.getInstance().getResourceManager().open(base);
             var image = NativeImage.read(NativeImage.Format.RGBA, input)) {
            int w = image.getWidth(), h = image.getHeight();
            boolean[] pixels = new boolean[w*h];
            for (int y=0; y<h; ++y) for (int x=0; x<w; ++x) {
                pixels[y*w+x] = (image.getPixelRGBA(x,y) >>> 24) / 255F >= 0.1F;
            }
            return new Mask(w,h,pixels);
        } catch (IOException | RuntimeException ex) {
            LogUtils.getLogger().warn("Cannot read overlay mask {}", base, ex);
            return new Mask(1,1,new boolean[1]);
        }
    }

    record Rect(int left, int top, int right, int bottom) {}

    static final class Mask {
        final int width, height;
        private final boolean[] pixels;
        private final Map<Rect,Rect[]> regions = new HashMap<>();

        Mask(int width, int height, boolean[] pixels) {
            this.width=width;
            this.height=height;
            this.pixels=pixels;
        }

        Rect[] regions(Rect face) {
            return regions.computeIfAbsent(face, this::split);
        }

        // 合并相邻行同宽的可见段。缓存只含纹理位置，不缓存实体的姿势或帧时间。
        private Rect[] split(Rect face) {
            if (face.left==face.right || face.top==face.bottom) return EMPTY;
            var result = new ArrayList<Rect>();
            Map<Integer,Integer> last = new HashMap<>();
            for (int y=face.top; y<face.bottom; y++) {
                int row = Math.floorMod(y,height)*width;
                for (int x=face.left; x<face.right;) {
                    if (!pixels[row+Math.floorMod(x,width)]) { x++; continue; }
                    int start=x++;
                    while (x<face.right && pixels[row+Math.floorMod(x,width)]) x++;
                    Integer index=last.get(start);
                    if (index!=null) {
                        Rect prev=result.get(index);
                        if (prev.bottom==y && prev.right==x) {
                            result.set(index,new Rect(start,prev.top,x,y+1));
                            continue;
                        }
                    }
                    last.put(start,result.size());
                    result.add(new Rect(start,y,x,y+1));
                }
            }
            return result.toArray(Rect[]::new);
        }
    }

    private final VertexConsumer target;
    private final Mask mask;
    private final float[] x=new float[4], y=new float[4], z=new float[4], u=new float[4], v=new float[4];
    private int index, overlay, light;
    private float r,g,b,a,nx,ny,nz;

    MaskedSwirl(VertexConsumer target, Mask mask) {
        this.target=target;
        this.mask=mask;
    }

    @Override public VertexConsumer vertex(double x,double y,double z) {
        this.x[index]=(float)x; this.y[index]=(float)y; this.z[index]=(float)z; return this;
    }
    @Override public VertexConsumer uv(float u,float v) { this.u[index]=u; this.v[index]=v; return this; }
    @Override public VertexConsumer color(int r,int g,int b,int a) { defaultColor(r,g,b,a); return this; }
    @Override public void defaultColor(int r,int g,int b,int a) { this.r=r/255F; this.g=g/255F; this.b=b/255F; this.a=a/255F; }
    @Override public void unsetDefaultColor() { r=g=b=a=1; }
    @Override public VertexConsumer normal(float x,float y,float z) { nx=x; ny=y; nz=z; return this; }
    @Override public VertexConsumer overlayCoords(int lo,int hi) { overlay=(lo&65535)|(hi<<16); return this; }
    @Override public VertexConsumer uv2(int lo,int hi) { light=(lo&65535)|(hi<<16); return this; }

    // ModelPart 每面四个顶点共享颜色、光照和法线。走整顶点入口避免脉冲颜色量化。
    @Override public void vertex(float x,float y,float z,float r,float g,float b,float a,float u,float v,
                                 int overlay,int light,float nx,float ny,float nz) {
        vertex(x,y,z); uv(u,v); normal(nx,ny,nz);
        this.r=r; this.g=g; this.b=b; this.a=a; this.overlay=overlay; this.light=light;
        endVertex();
    }

    @Override public void endVertex() {
        if (++index<4) return;
        index=0;
        int l=Math.round(Math.min(u[0],u[2])*mask.width), h=Math.round(Math.max(u[0],u[2])*mask.width);
        int t=Math.round(Math.min(v[0],v[2])*mask.height), d=Math.round(Math.max(v[0],v[2])*mask.height);
        Rect face=new Rect(l,t,h,d);
        Rect[] pieces=mask.regions(face);
        if (pieces.length==1 && pieces[0].equals(face)) {
            for (int i=0;i<4;i++) emit(x[i],y[i],z[i],u[i],v[i]);
            return;
        }
        // 取原面沿 U、V 的两条边，保持镜像面绕序以及骨骼变换后的实际位置。
        int i=u[1]!=u[0]?1:3, j=4-i;
        for (Rect piece:pieces) for (int k=0;k<4;k++) {
            float s=(u[k]<u[(k+2)%4]?piece.left:piece.right)/(float)mask.width;
            float q=(v[k]<v[(k+2)%4]?piece.top:piece.bottom)/(float)mask.height;
            float du=(s-u[0])/(u[i]-u[0]), dv=(q-v[0])/(v[j]-v[0]);
            emit(at(x,i,j,du,dv),at(y,i,j,du,dv),at(z,i,j,du,dv),s,q);
        }
    }

    private static float at(float[] p,int i,int j,float du,float dv) {
        return p[0]+(p[i]-p[0])*du+(p[j]-p[0])*dv;
    }
    private void emit(float x,float y,float z,float u,float v) {
        target.vertex(x,y,z,r,g,b,a,u,v,overlay,light,nx,ny,nz);
    }
}
