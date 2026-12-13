package SFire.content;

import SFire.SFireMod;
import SFire.expand.unittype.*;
import arc.graphics.Color;
import arc.math.Interp;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.*;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.entities.pattern.*;
import mindustry.gen.EntityMapping;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.BuildWeapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;

import static SFire.SFireMod.name;

public class SFSpaceUnits {

    public static Weapon copy(Weapon weapon, float x, float y) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        return n;
    }
    public static Weapon copyMirror(Weapon weapon, float x, float y) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        n.mirror = true;
        return n;
    }

    public static Weapon copyRotate(Weapon weapon, float x, float y, float br) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        n.baseRotation = br;
        return n;
    }
    public static Weapon copyRotRel(Weapon weapon, float x, float y, float br, float re) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        n.baseRotation = br;
        n.reload = n.reload + re;
        return n;
    }

    static {
        EntityMapping.nameMap.put(SFireMod.name("arma"), SpaceUnitEntity::new);
    }

    public static UnitType
        rat, cox,
        drift, ionize, synthesizer,
        ship11, ship12, ship13,
        ship21, ship22, ship23,
        ship31, ship32, ship33,
        ship41, ship42, ship43
    ;
    public static void loadUnit(){
        rat = new UnitType("rat"){{
            constructor = UnitTypes.gamma.constructor;
            outlineColor = SFColor.darkOutline;
            coreUnitDock = true;
            aiController = BuilderAI::new;

            lowAltitude = true;
            flying = true;
            rotateSpeed = 7;
            speed = 21 /7.5f;
            drag = 0.04f;
            accel = 0.05f;
            hitSize = 20;

            buildRange = 180;
            buildSpeed = 1.5f;
            drawBuildBeam = false;
            weapons.add(new BuildWeapon(name("rat-weapon")){{
                mirror = false;
                rotate = true;
                rotateSpeed = 7;
                x = -15/4f;
                y = -14/4f;
                top = true;
            }});
            faceTarget = false;

            mineBeamOffset = 42/4f;
            mineWalls = true;
            //mineFloor =  false;
            itemCapacity = 150;
            mineRange = 80;
            mineTier = 4;
            mineSpeed = 4.5f;

            health = 650;
            engineOffset = 12f;
            engineSize = 3f;
            setEnginesMirror(new UnitEngine(28/4f,-37/4f, 2f, -45f));
            /*abilities.add(new StatusFieldAbility(SFStatusEffects.fastBuild, 300, 360, 90) {{
                applyEffect = Fx.heal;
                activeEffect = new WaveEffect() {{
                    sides = 6;
                    lifetime = 60;
                    sizeTo = 90;
                    strokeFrom = 2f;
                    colorTo = colorFrom = Pal.heal;
                    interp = Interp.circleOut;
                }};
            }});*/

        }};
        cox = new UnitType("cox"){{
            constructor = UnitTypes.gamma.constructor;
            outlineColor = SFColor.darkOutline;
            coreUnitDock = true;
            aiController = BuilderAI::new;

            lowAltitude = true;
            flying = true;
            rotateSpeed = 5;
            speed = 15 /7.5f;
            drag = 0.05f;
            accel = 0.06f;
            hitSize = 32;

            buildRange = 26*8;
            buildSpeed = 3f;
            drawBuildBeam = false;
            weapons.add(new BuildWeapon(name("rat-weapon")){{
                mirror = false;
                rotate = true;
                rotateSpeed = 7;
                x = -35/4f;
                y = 17/4f;
                top = true;
            }});

            faceTarget = false;

            itemCapacity = 150;

            health = 2200;
            engineOffset = 20f;
            engineSize = 3.5f;
            setEnginesMirror(new UnitEngine(36/4f,-82/4f, 3.5f, -90));
            abilities.add(new StatusFieldAbility(SFStatusEffects.fastBuild, 360, 360, 15*8) {{
                applyEffect = Fx.heal;
                activeEffect = new WaveEffect() {{
                    sizeTo = 15*8;
                    strokeFrom = 8f;
                    colorTo = colorFrom = Pal.heal;
                    interp = Interp.circleOut;
                }};
            }});


            weapons.add(new RepairBeamWeapon(name("cox-weapon")) {{
                mirror = false;
                x = -17/4f;
                y = -13/4f;
                shootY = 4;
                rotateSpeed = 8f;
                beamWidth = 0.8f;
                repairSpeed = 3f;
                targetUnits = false;
                targetBuildings = true;
                bullet = new BulletType() {{
                    maxRange = 22*8;
                }};
            }},new RepairBeamWeapon(name("cox-weapon")) {{
                mirror = false;
                x = 11/4f;
                y = 25/4f;
                shootY = 4;
                rotateSpeed = 8f;
                beamWidth = 0.8f;
                repairSpeed = 3f;
                targetUnits = false;
                targetBuildings = true;
                bullet = new BulletType() {{
                    maxRange = 22*8;
                }};
            }});
        }};
        drift = new UnitType("drift"){{
            constructor = UnitTypes.mega.constructor;
            defaultCommand = UnitCommand.repairCommand;
            outlineColor = SFColor.darkOutline;
            health = 730f;
            armor = 3;
            hitSize = 18f;

            rotateSpeed = 6f;
            speed = 22 /7.5f;
            drag = 0.03f;
            accel = 0.04f;

            isEnemy = false;
            flying = true;
            payloadCapacity = 3*3 * (8*8);
            itemCapacity = 180;

            moveSound = Sounds.loopExtract;
            setEnginesMirror(
                    new UnitEngine(30/4f,-27/4f, 2.3f, -45f),
                    new UnitEngine(30/4f,28/4f,2.3f,45));
            abilities.add(new MoveEffectAbility(0f, -7f, Pal.sapBulletBack, Fx.missileTrailShort, 4f){{
                interval = 10;
                teamColor = true;
            }});

            weapons.add(new RepairBeamWeapon(name("rat-weapon")) {{
                mirror = false;
                x = 0;
                y = -4f;
                shootY = 3;
                rotateSpeed = 5f;
                beamWidth = 0.6f;
                repairSpeed = 2f;
                targetBuildings = true;
                bullet = new BulletType() {{
                    maxRange = 8*15;
                }};
            }},new Weapon(name("drift-heal")){{
                shootSound = Sounds.shootLaser;
                reload = 60f;
                x = 0f;
                rotate = false;
                mirror = false;
                shootY = 9;
                bullet = new BasicBulletType(5f, 10, "circle-bullet"){{
                    lifetime = 15 *8 /5f;
                    healPercent = 10f;
                    collidesTeam = true;
                    keepVelocity = false;

                    backColor = Pal.heal;
                    frontColor = Color.white;
                    trailColor = Pal.heal;
                    width = 6;
                    height = 9;
                    shrinkY = 0;
                    reflectable = false;
                    hittable = false;
                    laserBullet = true;

                    smokeEffect = Fx.hitLaser;
                    hitEffect = Fx.hitLaser;
                    despawnEffect = Fx.hitLaser;
                    lightColor = Pal.heal;
                    lightOpacity = 0.6f;
                }};
            }});
        }};
        ionize = new UnitType("ionize"){{
            constructor = UnitTypes.poly.constructor;
            defaultCommand = UnitCommand.rebuildCommand;
            outlineColor = SFColor.darkOutline;
            health = 600f;
            armor = 5;
            hitSize = 18f;

            rotateSpeed = 6f;
            speed = 20 /7.5f;
            drag = 0.03f;
            accel = 0.04f;

            isEnemy = false;
            flying = true;
            itemOffsetY = 26/4f;
            itemCapacity = 80;
            mineBeamOffset = 46/4f;
            mineRange = 64;
            mineTier = 5;
            mineSpeed = 3;
            mineFloor = false;
            mineWalls = true;
            mineItems.add(SFItems.chromium,SFItems.rubidium);

            engineOffset = 48/4f;
            engineSize = 3f;

            drawBuildBeam = false;
            buildSpeed = 1.5f;
            weapons.add(new BuildWeapon(){{
                rotate = false;
                x = 26/4f;
                y = 18/4f;
                layerOffset = -0.001f;
            }});
            faceTarget = false;
        }};
        synthesizer = new UnitType("synthesizer") {{
            constructor = UnitTypes.assemblyDrone.constructor;
            outlineColor = SFColor.darkOutline;
            health = 700;
            flying = true;
            controller = u -> new AssemblerAI();
            speed = 1.15f;
            rotateSpeed = 2.5f;
            hitSize = 16;
            payloadCapacity = 0f;
            itemCapacity = 0;
            isEnemy = false;
            hidden = false;

            useUnitCap = false;
            logicControllable = false;
            playerControllable = false;
            allowedInPayloads = false;
            createWreck = false;

            buildBeamOffset = 21/4f;
            engineSize = 0;
            setEnginesMirror(
                    new UnitEngine(-8f, -11, 2.2f, 225),
                    new UnitEngine(-11f, -4, 2.5f, 225));

            parts.add(new ShapePart() {{
                color = Pal.accent;
                y = 21/4f;
                layer = Layer.buildBeam;
                circle = false;
                sides = 4;
                hollow = false;
                radius = 1.5f;
                rotateSpeed = 0.2f;
            }});

            weapons.add(new RepairBeamWeapon(name("rat-weapon")) {{
                mirror = false;
                x = 0;
                y = -4f;
                shootY = 3;
                rotateSpeed = 5f;
                beamWidth = 0.6f;
                repairSpeed = 1.5f;
                bullet = new BulletType() {{
                    maxRange = 8*10;
                }};
            }});
        }};

        Weapon spaceCan1 = new Weapon(name("space-cannon")){{
            reload = 20;
            rotate = true;
            rotateSpeed = 6;
            mirror = false;

            shootY = 2;
            shootSound = Sounds.shootSublimate;
            bullet = new BasicBulletType(8, 100){{
                lifetime = 36;
                trailColor = backColor = SFColor.tayrDark;
                frontColor = SFColor.tayrLight;
                width = 12;
                height = 6;
                trailLength = 6;
                trailWidth = 2;
            }};
        }};
        Weapon spaceMount = new Weapon(name("space-mount")){{
            reload = 45;
            rotate = true;
            rotateSpeed = 7;
            mirror = false;
            top = true;

            shootY = 53/4f;
            shootSound = Sounds.shootLocus;
            bullet = new BasicBulletType(8, 100){{
                lifetime = 36;
                trailColor = backColor = SFColor.tayrDark;
                frontColor = SFColor.tayrLight;
                width = 12;
                height = 6;
                trailLength = 6;
                trailWidth = 2;
            }};
            parts.add(new RegionPart("-barrel"){{
                x = y = 0;
                moveY = -4;
                under = true;
                progress = PartProgress.recoil;
            }});
        }};
        Weapon spaceGun = new Weapon(name("space-gun")){{
            reload = 26 +3*5;
            rotate = true;
            rotateSpeed = 10;
            mirror = false;

            recoil = 1.4f;
            recoilTime = 30;
            shootY = 7;
            shoot = new ShootAlternate(3);
            shoot.shots = 6;
            shoot.shotDelay = 3;
            shootSound = Sounds.shootElude;
            bullet = new LaserBoltBulletType(8,11){{
                lifetime = 35;
                backColor = hitColor = trailColor =  SFColor.tayrLight;
                frontColor = Color.white;
                lightColor = SFColor.tayrLight;

                trailLength = 10;
                trailWidth = 2;
                width = 2;
                height = 12;
                hitEffect = Fx.hitBulletColor;
                despawnEffect = Fx.hitLaserColor;
                shootEffect = Fx.shootSmallColor;
                smokeEffect = Fx.none;
            }};
        }};
        Weapon spacePoint = new PointDefenseWeapon(name("space-point")){{
            reload = 30;
            targetInterval = 20;
            targetSwitchInterval = 10f;
            rotateSpeed = 12;
            shootY = 1.25f;
            mirror = false;
            bullet = new BulletType() {{
                shootEffect = Fx.sparkShoot;
                maxRange = 45 * 8;
                damage = 75;
                hitColor = SFColor.tayrDark;
                hitEffect = Fx.hitSquaresColor;
            }};
        }};

        ship11 = new SpaceUnitType("arma"){{
            constructor = SpaceUnitEntity::new;

            flying = true;
            lowAltitude = true;
            faceTarget = false;
            speed = 2;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 3;

            hitSize = 30;
            health = 1500;
            armor = 14;

            lightRadius = hitSize * 1.5f;
            engineOffset = 108/4f;
            engineSize = 5.5f;
            setEnginesMirror(
                    new UnitEngine(54/4f, -96/4f-2, 2f, -90f));

            weapons.add(copyRotate(spaceCan1,0,-6,0));
        }};

        ship12 = new SpaceUnitType("bifurca"){{
            healStayTime = 15 *60f;
            faceTarget = true;

            speed = 1;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 2;

            hitSize = 48;
            health = 1500;
            armor = 14;

            lightRadius = hitSize * 1.5f;
            engineOffset = 106/4f;
            engineSize = 5f;
            setEnginesMirror(
                    new UnitEngine(55/4f, -152/4f-2, 3f, -90f),
                    new UnitEngine(80/4f, -133/4f-2, 3f, -90f));
            weapons.addAll(
                    new Weapon(name("bifurca-mine")){{
                        x = shootY = 0;
                        shoot = new ShootBarrel(){{
                            barrels = new float[]{
                                    35/4f,155/4f,0,
                                    -35/4f,155/4f,0,
                                    -55/4f,150/4f,0,
                                    55/4f,150/4f,0
                            };
                            shots = 2;
                            shotDelay = 20;
                        }};

                        reload = 160;
                        shootCone = 10;
                        shootSound = Sounds.shootMissilePlasma;
                        bullet = new MissileBulletType(4,220){{
                            splashDamage = 120;
                            splashDamageRadius = 60;
                            lifetime = 70f;
                            width = 10;
                            height = 40;
                            homingDelay = 35;

                            frontColor = hitColor = SFColor.tayrLight;
                            backColor = trailColor = SFColor.tayrDark;
                            trailEffect = Fx.none;
                            trailLength = 16;
                            trailWidth = 2;

                            shootEffect = Fx.shootBigColor;
                            hitSound = Sounds.explosionQuad;
                            hitEffect = new WrapEffect(Fx.dynamicSpikes,hitColor,splashDamageRadius);
                            despawnEffect = Fx.titanExplosionSmall;
                        }};
                    }},
                    copyMirror(spaceGun,45/4f,25/4f),
                    copyMirror(spaceGun,-53/4f,-60/4f),
                    copy(spaceMount,0,-12f)
            );
        }};

        ship13 = new SpaceUnitType("cinnabar"){{
            healStayTime = 30 *60f;

            speed = 0.5f;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 1;
            hitSize = 55;
            health = 1500;
            armor = 14;

            lightRadius = hitSize * 1.5f;
            engineSize = 0;
            setEnginesMirror(
                    new UnitEngine(108/4f, -169/4f-2, 4f, -90f),
                    new UnitEngine(76/4f, -192/4f-2, 4f, -90f),
                    new UnitEngine(46/4f, -218/4f-2, 4f, -90f));
            weapons.addAll(
                    new Weapon(name("cinnabar-laser")){{
                        reload = 140;
                        x = 0;
                        y = 66/4f;
                        shootY = 30/4f;
                        rotate = true;
                        rotateSpeed = 4;
                        recoil = 0;
                        mirror = false;
                        shootSound = SFSounds.shortLaser;
                        shootSoundVolume = 5;
                        bullet = new RailBulletType() {{
                            damage = 500f;
                            length = 60 * 8f;
                            smokeEffect = Fx.smokeCloud;
                            shootEffect = new ParticleEffect() {{
                                line = true;
                                particles = 9;
                                lenFrom = 10;
                                strokeFrom = 1.5f;
                                baseLength = 160;
                                length = cone = 0;
                                sizeInterp = Interp.pow3In;
                                lifetime = 20;
                                colorFrom = colorTo = SFColor.tayrDark;
                            }};
                            hitColor = SFColor.tayrDark;
                            lineEffect = Fx.chainLightning;
                        }};
                    }},
                    new Weapon(name("cinnabar-laser")){{
                        reload = 140;
                        x = 0;
                        y = -133/4f;
                        shootY = 30/4f;
                        rotate = true;
                        rotateSpeed = 4;
                        recoil = 0;
                        mirror = false;
                        shootSound = SFSounds.shortLaser;
                        shootSoundVolume = 5;
                        bullet = new RailBulletType() {{
                            damage = 500f;
                            length = 60 * 8f;
                            smokeEffect = Fx.smokeCloud;
                            shootEffect = new ParticleEffect() {{
                                line = true;
                                particles = 9;
                                lenFrom = 10;
                                strokeFrom = 1.5f;
                                baseLength = 160;
                                length = cone = 0;
                                sizeInterp = Interp.pow3In;
                                lifetime = 20;
                                colorFrom = colorTo = SFColor.tayrDark;
                            }};
                            hitColor = SFColor.tayrDark;
                            lineEffect = Fx.chainLightning;
                        }};
                    }},

                    copyMirror(spaceGun,48/4f,36/4f),
                    copyMirror(spaceGun,-107/4f,-60/4f),
                    copyMirror(spacePoint,54/4f,98/4f),
                    copyMirror(spacePoint,-68/4f,-96/4f)
            );
        }};
    }
}
