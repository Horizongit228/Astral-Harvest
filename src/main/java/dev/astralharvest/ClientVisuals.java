package dev.astralharvest;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=AstralHarvest.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientVisuals {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(AstralHarvest.ROOT_ENTITY.get(),RootRenderer::new);
    }
    public static final class RootRenderer implements BlockEntityRenderer<RootEntity> {
        private static final ResourceLocation WHITE=ResourceLocation.fromNamespaceAndPath(AstralHarvest.ID,"textures/effect/white.png");
        public RootRenderer(BlockEntityRendererProvider.Context ctx) {}
        @Override public boolean shouldRenderOffScreen(RootEntity e) { return true; }
        @Override public void render(RootEntity e,float partial,PoseStack stack,MultiBufferSource buffers,int light,int overlay) {
            var s=e.getBlockState(); if(e.getLevel()==null||!s.getValue(RootBlock.ATTUNED)) return;
            double t=(e.getLevel().getGameTime()+partial)*.035;
            int age=s.getValue(RootBlock.AGE); var k=RootBlock.kind(s);
            int[] rgb=switch(k){case STAR->new int[]{71,232,255};case MOON->new int[]{194,142,255};case TOWER->new int[]{255,99,132};};
            VertexConsumer v=buffers.getBuffer(RenderType.entityTranslucent(WHITE));
            stack.pushPose(); stack.translate(.5,.08,.5);
            ring(v,stack.last(),.72,.026,0,t,rgb,185,72);
            ring(v,stack.last(),.94,.012,.025,-t*.6,rgb,120,72);
            for(int i=0;i<6;i++) { double a=t*.45+i*Math.PI/3; line(v,stack.last(),Math.cos(a)*.72,Math.sin(a)*.72,Math.cos(a+2*Math.PI/3)*.72,Math.sin(a+2*Math.PI/3)*.72,.035,.009,rgb,105); }
            if(age>0){
                double h=age==1?1.0:age==2?2.4:(k==GrowthPlan.Kind.STAR?4.45:5.45);
                ring(v,stack.last(),.59+Math.sin(t)*.05,.022,h,t*1.5,rgb,160,64);
                for(int i=0;i<12;i++) { double a=t+i*Math.PI/6; double b=a+.12; line(v,stack.last(),Math.cos(a)*.84,Math.sin(a)*.84,Math.cos(b)*1.06,Math.sin(b)*1.06,h,.025,rgb,180); }
            }
            stack.popPose();
        }
        private static void ring(VertexConsumer v,PoseStack.Pose p,double r,double w,double y,double t,int[] c,int alpha,int n) {
            for(int i=0;i<n;i++){ if(i%9==8) continue; double a=t+i*2*Math.PI/n,b=t+(i+1)*2*Math.PI/n; line(v,p,Math.cos(a)*r,Math.sin(a)*r,Math.cos(b)*r,Math.sin(b)*r,y,w,c,alpha); }
        }
        private static void line(VertexConsumer v,PoseStack.Pose p,double ax,double az,double bx,double bz,double y,double w,int[] c,int alpha) {
            double dx=bx-ax,dz=bz-az,len=Math.hypot(dx,dz); if(len<.0001)return; double nx=-dz/len*w,nz=dx/len*w;
            vertex(v,p,ax+nx,y,az+nz,c,alpha,0,0);vertex(v,p,bx+nx,y,bz+nz,c,alpha,1,0);vertex(v,p,bx-nx,y,bz-nz,c,alpha,1,1);vertex(v,p,ax-nx,y,az-nz,c,alpha,0,1);
        }
        private static void vertex(VertexConsumer v,PoseStack.Pose p,double x,double y,double z,int[] c,int alpha,float u,float vv){
            v.addVertex(p,(float)x,(float)y,(float)z).setColor(c[0],c[1],c[2],alpha).setUv(u,vv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p,0,1,0);
        }
    }
}
