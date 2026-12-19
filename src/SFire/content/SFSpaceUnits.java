package SFire.content;

import SFire.SFireMod;
import SFire.expand.unittype.*;
import arc.graphics.Color;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.geom.Vec2;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.*;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.content.UnitTypes;
import mindustry.entities.Effect;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.*;
import mindustry.entities.part.*;
import mindustry.entities.pattern.*;
import mindustry.gen.EntityMapping;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.BuildWeapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;

import static SFire.SFireMod.name;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.stroke;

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

    public static UnitType
        rat, cox,
        drift, ionize, synthesizer, replacer,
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
                    maxRange = 8*13;
                }};
            }});
        }};
        replacer = new UnitType("replacer") {{
            constructor = UnitTypes.oct.constructor;
            outlineColor = SFColor.darkOutline;
            health = 2200;
            armor = 12;
            flying = true;
            aiController = FlyingFollowAI::new;

            drag = 0.03f;
            accel = 0.04f;
            speed = 16 /7.5f;
            rotateSpeed = 8f;

            hitSize = 24;
            payloadCapacity = 0f;
            itemCapacity = 0;
            isEnemy = false;
            lowAltitude = true;

            setEnginesMirror(
                    new UnitEngine(49/4f, 31/4f, 2.3f, 45),
                    new UnitEngine(-56/4f, -37/4f, 2.8f, 225),
                    new UnitEngine(-35/4f, -56/4f, 2.8f, 225));
            engineSize = 0;

            abilities.add(new EnergyFieldAbility(80, 120, 8*25) {{
                healPercent = 1.5f;
                effectRadius = 4;
                y = 15/4f;
                sectors = 3;
                sectorRad = 0.2f;
                sameTypeHealMult = 0.5f;
                shootSound = Sounds.shootEnergyField;
                hitEffect = new ParticleEffect() {{
                    particles = 1;
                    sizeFrom = 8;
                    lifetime = 25;
                    colorFrom = Pal.heal;
                    colorTo = Pal.heal.cpy().a(0);
                }};
                damageEffect = Fx.chainLightning;
                status = StatusEffects.shocked;
                statusDuration = 60;
                maxTargets = 8;
            }});

            weapons.add(new RepairBeamWeapon(name("replacer-heal")) {{
                mirror = false;
                x = 0;
                y = 15/4f;
                shootY = 0;
                rotateSpeed = 10f;
                beamWidth = 0.8f;
                repairSpeed = 8f;
                bullet = new BulletType() {{
                    maxRange = 8 * 25;
                }};
            }});
        }};

        Weapon spaceCan1 = new Weapon(name("space-cannon")){{
            reload = 20;
            rotate = true;
            rotateSpeed = 6;
            mirror = false;

            shootY = 2;
            shootSound = Sounds.shootCleroi;
            bullet = new BasicBulletType(8, 100){{
                lifetime = 36;
                trailColor = backColor = SFColor.tayrLight;
                frontColor = Color.white;
                width = 12;
                height = 8;
                trailLength = 6;
                trailWidth = 2.5f;

                hitEffect = new ExplosionEffect(){{
                    lifetime = 60;
                    smokeColor = Pal.gray;
                    smokeSize = 4.5f;
                    smokes = 6;
                    sparkColor = SFColor.tayrLight;
                    sparkLen = 16;
                    sparkStroke = 2f;
                    sparks = 11;
                    waveRad = 0;
                }};
                despawnEffect = Fx.none;
            }};
        }};//射程36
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
        }};//射程36
        Weapon spaceGun = new Weapon(name("space-gun")){{
            reload = 60 +3*5;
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
            bullet = new LaserBoltBulletType(8,30){{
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
        }};//射程35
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
        }};//射程45

        ship11 = new SpaceUnitType("arma"){{
            stayTime = 15 *60f;
            speed = 2;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 3;

            hitSize = 45;
            health = 2500;
            armor = 14;

            lightRadius = hitSize * 1.5f;
            engineOffset = 26;
            engineSize = 6.2f;
            setEnginesMirror(
                    new UnitEngine(13.75f, -25, 3f, -90f));

            weapons.add(copyRotate(spaceCan1,0,-6,0));
        }};
        ship21 = new SpaceUnitType("piercer"){{
            speed = 2.36f;
            drag = 0.08f;
            accel = 0.09f;
            rotateSpeed = 4.5f;

            hitSize = 40;
            health = 2300;
            armor = 8;

            lightRadius = hitSize * 1.5f;
            engineOffset = 13f;
            engineSize = 10f;

            circleTarget = faceTarget = true;
            circleTargetRadius = 130f;
            targetUnderBlocks = true;

            weapons.add(copyRotRel(spaceCan1,0,-6,0,30),
                    new Weapon(name("piercer-weapon")){{
                        top = false;
                        mirror = false;
                        x = 0f;
                        shootY = 43/4f;
                        inaccuracy = 2;

                        shootSound = Sounds.shootElude;
                        rotate = false;
                        reload = 60f;
                        shootCone = 5;

                        shoot = new ShootAlternate(26){{
                            shotDelay = 6;
                            shots = 4;
                        }};
                        bullet = new RailBulletType() {{
                            hittable = false;
                            damage = 65;
                            pierce = false;
                            //pointEffectSpace = 4;
                            pierceDamageFactor = 1f;
                            hitColor = SFColor.tayrDark;
                            lineEffect = new Effect(20f, e -> {
                                if(!(e.data instanceof Vec2 v)) return;

                                color(e.color);
                                stroke(e.fout() * 1.9f + 1.1f);

                                e.scaled(14f, b -> {
                                    stroke(b.fout() * 3f);
                                    color(e.color);
                                    Lines.line(e.x, e.y, v.x, v.y);
                                });
                            });
                            endEffect = new Effect(14, e -> {
                                color(e.color);
                                Drawf.tri(e.x, e.y, e.fout() * 3f, 7f, e.rotation);
                            });
                            smokeEffect = Fx.none;
                            hitEffect = new ParticleEffect() {{
                                line = true;
                                particles = 7;
                                length = 48;
                                lenTo = 16;
                                strokeTo = 2;
                                sizeInterp = Interp.slope;
                                cone = 45;
                                lifetime = 22;
                                colorFrom = hitColor;
                                colorTo = SFColor.tayrDark;
                            }};
                            status = StatusEffects.burning;
                            statusDuration = 180;
                            length = 120;
                        }};
                    }}
            );
        }};
        ship31 = new SpaceUnitType("vagris"){{
            stayTime = 18 *60f;
            speed = 1.8f;
            drag = 0.02f;
            accel = 0.025f;
            rotateSpeed = 2.4f;

            hitSize = 40;
            health = 3000;
            armor = 22;

            lightRadius = hitSize * 1.5f;
            engineSize = 0;
            setEnginesMirror(
                    new UnitEngine(-10.5f, -27, 3f, -90f));

            weapons.addAll(
                    copyRotRel(spaceGun,-48/4f,9/4f,0,5),
                    copyRotRel(spaceGun,48/4f,9/4f,0,5),
                    copyRotRel(spaceGun,0,-75/4f,0,-10),
                    new Weapon(name("space-missile")){{
                        x = 0;
                        y = -4f;
                        mirror = false;
                        rotate = true;
                        rotateSpeed = 6f;
                        reload = 260;
                        shoot = new ShootAlternate(12){{shots=2;shotDelay=26;}};

                        bullet = new MissileBulletType(6,120){{
                            height = 24;
                            width = 10;
                            shrinkY = 0;

                            lifetime = 40;
                            frontColor = SFColor.tayrLight;
                            backColor = trailColor = hitColor = SFColor.tayrDark;
                            trailLength = 8;
                            trailWidth = 3;

                            splashDamage = 220;
                            splashDamageRadius = 50;
                            followAimSpeed = 4;

                            hitSound = SFSounds.explosionbig;
                            hitSoundVolume = 3;
                            hitShake = 8;

                            despawnEffect =  hitEffect = new ExplosionEffect(){{
                                lifetime = 90;
                                smokeColor = Pal.gray;
                                smokeSize = 8f;
                                smokes = 8;
                                sparkColor = SFColor.tayrDark;
                                sparkRad = splashDamageRadius*1.5f;
                                sparkLen = 16;
                                sparkStroke = 2f;
                                sparks = 11;
                                waveRad = splashDamageRadius*1.3f;
                                waveStroke = 6;
                                waveLife = 30;
                                waveColor = SFColor.tayrDark;
                            }};

                            shootEffect = Fx.shootBigColor;
                        }};
                    }}
            );
        }};
        ship41 = new SpaceUnitType("shatter"){{
            stayTime = 15 *60f;
            speed = 2;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 3;

            hitSize = 45;
            health = 2800;
            armor = 14;

            lightRadius = hitSize * 1.5f;
            engineOffset = 32;
            engineSize = 9f;
            setEnginesMirror(
                    new UnitEngine(-18, -30, 3f, -90f));

            weapons.add(copyRotRel(spaceCan1,-4.5f,-6.75f,0,10),
                    new Weapon(name("shatter-missile")){{
                        x = 8;
                        y = -4;
                        mirror = false;
                        shoot = new ShootBarrel(){{
                            barrels = new float[]{
                                    0,0,-45,
                                    0,24,-45
                            };
                            shots = 2;
                            shotDelay = 30;
                        }};
                        rotate = false;
                        shootCone = 360;

                        shootSound = Sounds.shootMissileShort;
                        inaccuracy = 10;
                        reload = 400;


                        bullet = new MissileBulletType(8,260, "sfire-mod-missile1"){{
                            lifetime = 35;
                            width = 16;
                            height = 56;
                            shrinkY = 0;
                            frontColor = SFColor.missileGray;
                            backColor = trailColor = hitColor = SFColor.tayrLight;
                            trailLength = 30;
                            trailWidth = 3;

                            splashDamage = 220;
                            splashDamageRadius = 50;
                            homingDelay = 10;

                            hitSound = Sounds.explosionTitan;
                            hitSoundVolume = 5;
                            hitShake = 7.5f;

                            hitEffect = new ExplosionEffect(){{
                                smokeColor = SFColor.tayrDark.cpy().a(0.8f);
                                smokes = 6;
                                smokeRad = 50;
                                smokeSize = 8;
                                lifetime = 120;
                                sparks = 0;
                                waveLife = 30;
                                waveRad = 90;
                                waveStroke = 8;
                                waveColor = SFColor.tayrDark;
                            }};
                            despawnEffect = new ParticleEffect(){{
                                particles = 26;
                                length = 60;
                                interp = Interp.pow10Out;
                                sizeFrom = 13;
                                sizeInterp = Interp.pow5In;
                                lifetime = 125;
                                colorFrom = SFColor.tayrDark;
                                colorTo = SFColor.smoke.cpy().a(0.2f);
                            }};
                            shootEffect = Fx.shootBigColor;
                            smokeEffect = Fx.shootSmokeMissileColor;
                        }};
                    }});
        }};

        ship12 = new SpaceUnitType("bifurca"){{
            stayTime = 36 *60f;
            faceTarget = true;

            speed = 1;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 2;

            hitSize = 55;
            health = 12000;
            armor = 28;

            lightRadius = hitSize * 2f;
                engineOffset = 106/4f;
                engineSize = 5f;
            setEnginesMirror(
                    new UnitEngine(55/4f, -152/4f-2, 3.3f, -90f),
                    new UnitEngine(80/4f, -133/4f-2, 3.3f, -90f));
            weapons.addAll(
                    new Weapon(name("bifurca-mine")){{
                        x = shootY = 0;
                        rotate = false;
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
                        shootCone = 30;
                        shootSound = Sounds.shootMissilePlasma;
                        bullet = new MissileBulletType(4,220){{
                            splashDamage = 120;
                            splashDamageRadius = 60;
                            accel = 0.5f;
                            lifetime = 27f;
                            width = 10;
                            height = 40;
                            homingDelay = 10;

                            frontColor = SFColor.tayrLight;
                            backColor = trailColor = hitColor = SFColor.tayrDark;
                            trailInterval = 3;
                            trailEffect = new WaveEffect(){{
                                sides = 4;
                                colorFrom = backColor;
                                lifetime = 20;
                                sizeTo = 24;
                                strokeFrom = 3;
                                interp = Interp.slope;
                            }};
                            trailLength = 16;
                            trailWidth = 2;

                            shootEffect = Fx.shootBigColor;
                            hitSound = Sounds.explosionQuad;
                            hitEffect = new WrapEffect(Fx.dynamicSpikes,hitColor,splashDamageRadius);
                            despawnEffect = Fx.titanExplosionSmall;
                        }};
                    }},
                    copyMirror(spaceGun,45/4f,25/4f),
                    copyMirror(spaceGun,-53/4f,-60/4f)
            );
        }};

        ship13 = new SpaceUnitType("cinnabar"){{
            stayTime = 70 *60f;

            speed = 0.5f;
            drag = 0.04f;
            accel = 0.05f;
            rotateSpeed = 1;
            hitSize = 65;
            health = 48000;
            armor = 60;

            lightRadius = hitSize * 2.5f;
            engineSize = 0;
            setEnginesMirror(
                    new UnitEngine(108/4f, -169/4f-2, 4f, -90f),
                    new UnitEngine(76/4f, -192/4f-2, 4f, -90f),
                    new UnitEngine(46/4f, -218/4f-2, 4f, -90f));
            weapons.addAll(
                    new Weapon(name("cinnabar-laser")){{
                        reload = 260;
                        x = 0;
                        y = 66/4f;
                        shootY = 30/4f;
                        rotate = true;
                        rotateSpeed = 4;
                        recoil = 0;
                        mirror = false;
                        shootSound = SFSounds.shortLaser;
                        shootSoundVolume = 5;
                        shoot.shots = 3;
                        bullet = new RailBulletType() {{
                            damage = 200f;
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
                        reload = 300;
                        x = 0;
                        y = -133/4f;
                        shootY = 30/4f;
                        rotate = true;
                        rotateSpeed = 4;
                        recoil = 0;
                        mirror = false;
                        shootSound = SFSounds.shortLaser;
                        shootSoundVolume = 5;
                        shoot.shots = 3;
                        bullet = new RailBulletType() {{
                            damage = 220f;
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
