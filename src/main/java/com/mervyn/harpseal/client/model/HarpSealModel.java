package com.mervyn.harpseal.client.model;

import com.mervyn.harpseal.HarpSeal;
import com.mervyn.harpseal.client.render.HarpSealRenderState;
import com.mervyn.harpseal.entity.HarpSealEntity;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class HarpSealModel extends EntityModel<HarpSealRenderState> {
   public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(HarpSeal.id("harp_seal"), "main");
   // lines up with HarpSealEntity.animations
   private static final AnimationDefinition[] DEFINITIONS = {
         HarpSealAnimations.breathing,
         HarpSealAnimations.wink,
         HarpSealAnimations.sniffing,
         HarpSealAnimations.rotateEyebrow1,
         HarpSealAnimations.rotateEyebrow2,
         HarpSealAnimations.moveLeftEyebrow,
         HarpSealAnimations.moveRightEyebrow,
         HarpSealAnimations.headLookLeft,
         HarpSealAnimations.headLookRight,
         HarpSealAnimations.headLookUp,
         HarpSealAnimations.makeSound1,
         HarpSealAnimations.slapSideDefault,
         HarpSealAnimations.startWalking,
         HarpSealAnimations.walking,
         HarpSealAnimations.walkingLoop,
         HarpSealAnimations.bellySlide,
         HarpSealAnimations.stopWalking,
         HarpSealAnimations.danceIntro,
         HarpSealAnimations.danceLoop,
         HarpSealAnimations.flipperWave,
         HarpSealAnimations.worm,
         HarpSealAnimations.danceIntroToSpin,
         HarpSealAnimations.danceSpinToIntro,
         HarpSealAnimations.breakdance,
         HarpSealAnimations.breakdanceIn,
         HarpSealAnimations.breakdanceOut,
         HarpSealAnimations.fromNormalToSleeping,
         HarpSealAnimations.sleepingLoop,
         HarpSealAnimations.fromSleepingToNormal,
         HarpSealAnimations.fromNormalToStanding,
         HarpSealAnimations.standingLoop,
         HarpSealAnimations.fromStandingToNormal,
         HarpSealAnimations.slapSideWhenStanding,
         HarpSealAnimations.eat,
         HarpSealAnimations.panting,
         HarpSealAnimations.bite
   };
   public static final int ANIMATION_COUNT = DEFINITIONS.length;
   private static final int RUNNING = 14;
   private final ModelPart rootz;
   private final ModelPart head;
   private final ModelPart[] cosmetics;
   private final KeyframeAnimation[] animations = new KeyframeAnimation[ANIMATION_COUNT];
   private final KeyframeAnimation swimming;

   public HarpSealModel(ModelPart root) {
      super(root);
      this.rootz = root.getChild("rootz");
      this.head = this.rootz.getChild("head");
      this.cosmetics = new ModelPart[HarpSealEntity.COSMETICS.length];
      for (int i = 0; i < this.cosmetics.length; i++) {
         this.cosmetics[i] = this.head.getChild("cosmetic_" + HarpSealEntity.COSMETICS[i]);
      }
      for (int i = 0; i < ANIMATION_COUNT; i++) {
         this.animations[i] = DEFINITIONS[i].bake(root);
      }
      this.swimming = HarpSealAnimations.swimming.bake(root);
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition meshdefinition = new MeshDefinition();
      PartDefinition partdefinition = meshdefinition.getRoot();
      PartDefinition rootz = partdefinition.addOrReplaceChild("rootz", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, -5.0F));
      PartDefinition head = rootz.addOrReplaceChild(
         "head",
         CubeListBuilder.create().texOffs(62, 0).addBox(-5.0F, -3.5F, -9.5F, 10.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(0.0F, -6.6F, -1.5F, -0.1745F, 0.0F, 0.0F)
      );
      // name tag accessories, textured from the lower half of every coat texture
      head.addOrReplaceChild("cosmetic_santa", CubeListBuilder.create()
            .texOffs(0, 64).addBox(-4F, -5.5F, -8.5F, 8F, 2F, 6F)
            .texOffs(28, 64).addBox(-4.5F, -4.5F, -9F, 9F, 1F, 7F)
            .texOffs(0, 72).addBox(-3F, -7.5F, -7.5F, 6F, 2F, 4F)
            .texOffs(20, 72).addBox(-2F, -9.5F, -6.5F, 4F, 2F, 3F)
            .texOffs(34, 72).addBox(-0.5F, -11F, -5.5F, 2F, 2F, 2F)
            .texOffs(42, 72).addBox(0.5F, -12.5F, -5F, 2F, 2F, 2F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_party", CubeListBuilder.create()
            .texOffs(0, 78).addBox(-2.5F, -5.5F, -8F, 5F, 2F, 5F)
            .texOffs(20, 78).addBox(-1.5F, -7.5F, -7F, 3F, 2F, 3F)
            .texOffs(32, 78).addBox(-0.5F, -9.5F, -6F, 1F, 2F, 1F)
            .texOffs(36, 78).addBox(-1F, -10.5F, -6.5F, 2F, 1F, 2F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_crown", CubeListBuilder.create()
            .texOffs(44, 78).addBox(-3.5F, -5.5F, -9F, 7F, 2F, 1F)
            .texOffs(0, 85).addBox(-3.5F, -5.5F, -3F, 7F, 2F, 1F)
            .texOffs(16, 85).addBox(-3.5F, -5.5F, -8F, 1F, 2F, 5F)
            .texOffs(28, 85).addBox(2.5F, -5.5F, -8F, 1F, 2F, 5F)
            .texOffs(40, 85).addBox(-3.5F, -6.5F, -9F, 1F, 1F, 1F)
            .texOffs(44, 85).addBox(-0.5F, -6.5F, -9F, 1F, 1F, 1F)
            .texOffs(48, 85).addBox(2.5F, -6.5F, -9F, 1F, 1F, 1F)
            .texOffs(52, 85).addBox(-3.5F, -6.5F, -3F, 1F, 1F, 1F)
            .texOffs(56, 85).addBox(2.5F, -6.5F, -3F, 1F, 1F, 1F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_shades", CubeListBuilder.create()
            .texOffs(0, 92).addBox(-4.5F, -1.3F, -10.3F, 9F, 1F, 1F)
            .texOffs(20, 92).addBox(-4F, -0.8F, -10.3F, 3F, 2F, 1F)
            .texOffs(28, 92).addBox(1F, -0.8F, -10.3F, 3F, 2F, 1F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_scarf", CubeListBuilder.create()
            .texOffs(0, 104).addBox(-5.5F, 2.5F, -10F, 11F, 2F, 9F)
            .texOffs(40, 104).addBox(2.5F, 4.5F, -10.2F, 2F, 2F, 1F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_bowtie", CubeListBuilder.create()
            .texOffs(64, 64).addBox(-1F, 4.5F, -9.9F, 2F, 2F, 1F)
            .texOffs(70, 64).addBox(-4F, 4.5F, -9.7F, 3F, 2F, 1F)
            .texOffs(78, 64).addBox(1F, 4.5F, -9.7F, 3F, 2F, 1F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_flowers", CubeListBuilder.create()
            .texOffs(86, 64).addBox(-4F, -4.5F, -8.5F, 8F, 1F, 6F)
            .texOffs(114, 64).addBox(-3.5F, -5.5F, -9F, 1F, 1F, 1F)
            .texOffs(118, 64).addBox(-0.5F, -5.5F, -9F, 1F, 1F, 1F)
            .texOffs(122, 64).addBox(2.5F, -5.5F, -9F, 1F, 1F, 1F)
            .texOffs(64, 71).addBox(-4.5F, -5.5F, -6F, 1F, 1F, 1F)
            .texOffs(68, 71).addBox(3.5F, -5.5F, -6F, 1F, 1F, 1F)
            .texOffs(72, 71).addBox(-2F, -5.5F, -3F, 1F, 1F, 1F)
            .texOffs(76, 71).addBox(1F, -5.5F, -3F, 1F, 1F, 1F), PartPose.ZERO);
      head.addOrReplaceChild("cosmetic_pirate", CubeListBuilder.create()
            .texOffs(80, 71).addBox(-5.5F, -4.5F, -9F, 11F, 1F, 7F)
            .texOffs(64, 79).addBox(-3.5F, -7.5F, -8F, 7F, 3F, 5F)
            .texOffs(88, 79).addBox(-5.5F, -5.5F, -9F, 2F, 1F, 2F)
            .texOffs(96, 79).addBox(3.5F, -5.5F, -9F, 2F, 1F, 2F)
            .texOffs(104, 79).addBox(-0.5F, -6.5F, -8.2F, 1F, 1F, 1F), PartPose.ZERO);
      PartDefinition mouthPart = head.addOrReplaceChild(
         "mouthPart",
         CubeListBuilder.create().texOffs(106, 30).addBox(-1.5F, -0.5F, -0.075F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
         PartPose.offset(0.0F, 3.85F, -9.5F)
      );
      PartDefinition upperMouth = head.addOrReplaceChild(
         "upperMouth",
         CubeListBuilder.create()
            .texOffs(38, 30)
            .addBox(-2.0F, -1.6667F, -2.0417F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(16, 30)
            .addBox(0.5F, -0.6667F, -2.0417F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(32, 30)
            .addBox(-0.5F, -1.1667F, -2.0417F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
            .texOffs(24, 30)
            .addBox(-2.5F, -0.6667F, -2.0417F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 2.6167F, -9.4583F)
      );
      PartDefinition nose = upperMouth.addOrReplaceChild(
         "nose",
         CubeListBuilder.create().texOffs(60, 31).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)),
         PartPose.offset(0.0F, -0.6667F, -1.0417F)
      );
      PartDefinition bottomMouth = upperMouth.addOrReplaceChild(
         "bottomMouth",
         CubeListBuilder.create().texOffs(50, 30).addBox(-1.5F, 0.25F, -2.75F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.0F, 0.5833F, 0.9583F)
      );
      PartDefinition leftEye = head.addOrReplaceChild(
         "leftEye",
         CubeListBuilder.create().texOffs(94, 30).addBox(-1.0F, -1.5F, -0.275F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)),
         PartPose.offset(2.3F, 0.25F, -9.15F)
      );
      PartDefinition leftEyeball = leftEye.addOrReplaceChild(
         "leftEyeball",
         CubeListBuilder.create().texOffs(94, 16).addBox(2.825F, -0.475F, -7.45F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(-3.9F, -1.1F, 6.85F)
      );
      PartDefinition rightEye = head.addOrReplaceChild(
         "rightEye",
         CubeListBuilder.create().texOffs(100, 30).addBox(-1.0F, -1.5F, -0.275F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.25F)),
         PartPose.offset(-2.3F, 0.25F, -9.15F)
      );
      PartDefinition rightEyeball = rightEye.addOrReplaceChild(
         "rightEyeball",
         CubeListBuilder.create().texOffs(94, 18).addBox(2.825F, -0.475F, -7.45F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.2F)),
         PartPose.offset(-2.75F, -1.1F, 6.85F)
      );
      PartDefinition leftEyebrow = head.addOrReplaceChild(
         "leftEyebrow",
         CubeListBuilder.create().texOffs(94, 20).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offset(1.9F, -2.0F, -9.1F)
      );
      PartDefinition rightEyebrow = head.addOrReplaceChild(
         "rightEyebrow",
         CubeListBuilder.create().texOffs(94, 22).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-1.9F, -2.0F, -9.1F)
      );
      PartDefinition body = rootz.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
      PartDefinition realBody = body.addOrReplaceChild("realBody", CubeListBuilder.create(), PartPose.offset(0.0F, -4.0F, 6.0F));
      PartDefinition rb1part1 = realBody.addOrReplaceChild(
         "rb1part1",
         CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, -10.0F, 10.0F, 9.0F, 21.0F, new CubeDeformation(0.35F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition realBody2 = realBody.addOrReplaceChild("realBody2", CubeListBuilder.create(), PartPose.offset(0.0F, 1.5F, 10.5F));
      PartDefinition rb2part1 = realBody2.addOrReplaceChild(
         "rb2part1",
         CubeListBuilder.create().texOffs(62, 16).addBox(-4.0F, -4.5F, -1.5F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.25F)),
         PartPose.offset(0.0F, 0.0F, 0.0F)
      );
      PartDefinition tail = realBody2.addOrReplaceChild(
         "tail",
         CubeListBuilder.create().texOffs(0, 30).addBox(-1.5F, -2.0F, -0.5F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.1F)),
         PartPose.offsetAndRotation(0.0F, -2.5F, 6.0F, -0.2618F, 0.0F, 0.0F)
      );
      PartDefinition rightHindLeg = realBody2.addOrReplaceChild(
         "rightHindLeg",
         CubeListBuilder.create().texOffs(98, 0).addBox(-0.5F, -3.5F, -2.5F, 1.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-1.0F, -0.5F, 7.0F, 0.1309F, 0.2182F, 0.0F)
      );
      PartDefinition leftHindLeg = realBody2.addOrReplaceChild(
         "leftHindLeg",
         CubeListBuilder.create().texOffs(98, 15).addBox(-0.5F, -3.5F, -2.5F, 1.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(1.0F, -0.5F, 7.0F, 0.0873F, -0.2182F, 0.0F)
      );
      PartDefinition leftFrontLeg = body.addOrReplaceChild(
         "leftFrontLeg",
         CubeListBuilder.create().texOffs(118, 0).addBox(-0.5F, -1.5F, -2.0F, 1.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(5.5F, -2.5F, 2.0F, 1.3177F, 0.3491F, -0.6109F)
      );
      PartDefinition leftFrontLeg2 = leftFrontLeg.addOrReplaceChild(
         "leftFrontLeg2",
         CubeListBuilder.create().texOffs(118, 20).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(0.5F, 3.5F, 0.0F)
      );
      PartDefinition rightFrontLeg = body.addOrReplaceChild(
         "rightFrontLeg",
         CubeListBuilder.create().texOffs(118, 10).addBox(-0.5F, -1.5F, -2.0F, 1.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offsetAndRotation(-5.5F, -2.5F, 2.0F, 1.3177F, -0.3491F, 0.6109F)
      );
      PartDefinition rightFrontLeg2 = rightFrontLeg.addOrReplaceChild(
         "rightFrontLeg2",
         CubeListBuilder.create().texOffs(118, 27).addBox(0.0F, 0.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
         PartPose.offset(-0.5F, 3.5F, 0.0F)
      );
      return LayerDefinition.create(meshdefinition, 128, 128);
   }

   @Override
   public void setupAnim(HarpSealRenderState state) {
      super.setupAnim(state);
      for (int i = 0; i < this.cosmetics.length; i++) {
         this.cosmetics[i].visible = HarpSealEntity.COSMETICS[i].equals(state.cosmetic);
      }
      if (state.isInWater) {
         this.rootz.xRot = state.xRot * Mth.DEG_TO_RAD;
         this.swimming.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, state.isBaby ? 2.5F : 5.0F, 20.0F);
      } else if (state.restState != HarpSealEntity.REST_SLEEPING) {
         this.head.yRot += state.yRot * Mth.DEG_TO_RAD * 0.5F;
         this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.5F;
      }
      for (int i = 0; i < ANIMATION_COUNT; i++) {
         this.animations[i].apply(state.animations[i], state.ageInTicks, i == RUNNING ? 4.0F : 1.0F);
      }
   }
}
