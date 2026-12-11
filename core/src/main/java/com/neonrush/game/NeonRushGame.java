package com.neonrush.game;
import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.*;
import java.util.Random;

/** Native 3D open-world prototype: procedural city, third-person movement and drivable car. */
public final class NeonRushGame extends ApplicationAdapter {
 private static final float GRID=34f;
 private final Random random=new Random(7319);
 private final Vector3 player=new Vector3(), target=new Vector3();
 private final Array<Model> models=new Array<>();
 private final Array<ModelInstance> city=new Array<>();
 private final Array<Car> traffic=new Array<>();
 private PerspectiveCamera camera; private ModelBatch batch; private Environment env;
 private SpriteBatch hud; private BitmapFont font; private ShapeRenderer shapes;
 private ModelInstance body,head,carBody,carRoof;
 private float yaw,moveX,moveY,stickX,stickY,lastX,heading,speed,time=18.5f;
 private boolean stick,drag,driving; private int width,height;

 @Override public void create(){
  width=Gdx.graphics.getWidth();height=Gdx.graphics.getHeight();
  batch=new ModelBatch();hud=new SpriteBatch();font=new BitmapFont();font.getData().setScale(1.1f);shapes=new ShapeRenderer();
  camera=new PerspectiveCamera(67,width,height);camera.near=.1f;camera.far=360;
  env=new Environment();env.set(ColorAttribute.createAmbientLight(.66f,.69f,.78f,1));
  env.add(new DirectionalLight().set(.92f,.88f,.78f,-.45f,-1,-.25f));
  buildCity();buildActors();buildTraffic();updateCamera();
  Gdx.input.setInputProcessor(new InputAdapter(){
   @Override public boolean keyDown(int k){if(k==Input.Keys.E||k==Input.Keys.ENTER)toggleCar();if(k==Input.Keys.ESCAPE||k==Input.Keys.BACK)Gdx.app.exit();return true;}
   @Override public boolean touchDown(int x,int y,int p,int b){
    lastX=x;if(x<width*.48f){stick=true;stickX=x;stickY=y;stick(x,y);}
    else{drag=true;if(x>width-190&&y>height-170)toggleCar();}return true;
   }
   @Override public boolean touchDragged(int x,int y,int p){if(stick&&x<width*.55f)stick(x,y);else if(drag){yaw-=(x-lastX)*.009f;lastX=x;}return true;}
   @Override public boolean touchUp(int x,int y,int p,int b){stick=false;drag=false;moveX=moveY=0;return true;}
  });
 }
 private void stick(float x,float y){float a=(x-stickX)/72,b=(stickY-y)/72,l=(float)Math.sqrt(a*a+b*b);if(l>1){a/=l;b/=l;}moveX=a;moveY=b;}
 private Model box(float w,float h,float d,Color c){
  Model m=new ModelBuilder().createBox(w,h,d,new Material(ColorAttribute.createDiffuse(c)),VertexAttributes.Usage.Position|VertexAttributes.Usage.Normal);models.add(m);return m;
 }
 private ModelInstance add(Model m,float x,float y,float z,float sx,float sy,float sz){ModelInstance i=new ModelInstance(m);i.transform.setToTranslation(x,y,z).scale(sx,sy,sz);city.add(i);return i;}
 private void buildCity(){
  add(box(290,.25f,290,new Color(.105f,.13f,.16f,1)),0,-.14f,0,1,1,1);
  Model rh=box(290,.08f,11,new Color(.055f,.065f,.08f,1)),rv=box(11,.09f,290,new Color(.055f,.065f,.08f,1));
  Model curb=box(290,.12f,1.2f,new Color(.3f,.32f,.34f,1));
  for(int n=-4;n<=4;n++){float p=n*GRID;add(rh,0,.02f,p,1,1,1);add(rv,p,.03f,0,1,1,1);add(curb,0,.12f,p-6.1f,1,1,1);add(curb,0,.12f,p+6.1f,1,1,1);add(curb,p-6.1f,.12f,0,1,1,1).transform.rotate(Vector3.Y,90);add(curb,p+6.1f,.12f,0,1,1,1).transform.rotate(Vector3.Y,90);}
  Color[] colors={new Color(.22f,.27f,.34f,1),new Color(.31f,.25f,.3f,1),new Color(.18f,.34f,.39f,1),new Color(.37f,.34f,.28f,1),new Color(.24f,.3f,.28f,1)};
  Model[] facade=new Model[colors.length];for(int i=0;i<colors.length;i++)facade[i]=box(1,1,1,colors[i]);
  Model neon=box(1,.035f,.035f,new Color(.08f,.78f,.91f,1));
  for(int gx=-4;gx<4;gx++)for(int gz=-4;gz<4;gz++){float cx=(gx+.5f)*GRID,cz=(gz+.5f)*GRID;int count=1+random.nextInt(3);
   for(int b=0;b<count;b++){float w=7+random.nextFloat()*8,d=7+random.nextFloat()*8,h=8+random.nextFloat()*(b==0?38:22),x=cx+(random.nextFloat()-.5f)*12,z=cz+(random.nextFloat()-.5f)*12;add(facade[random.nextInt(facade.length)],x,h/2,z,w,h,d);add(neon,x,h*.68f,z+d*.501f,w,1,1);}
  }
 }
 private void buildActors(){
  body=new ModelInstance(box(.8f,1.55f,.48f,new Color(.05f,.78f,.9f,1)));
  head=new ModelInstance(box(.55f,.55f,.55f,new Color(.83f,.65f,.49f,1)));
  carBody=new ModelInstance(box(2.1f,.72f,4.1f,new Color(.95f,.12f,.31f,1)));
  carRoof=new ModelInstance(box(1.65f,.72f,1.85f,new Color(.08f,.16f,.22f,1)));
  carBody.transform.setToTranslation(4,.65f,2);carRoof.transform.setToTranslation(4,1.25f,2);
 }
 private void buildTraffic(){
  Color[] c={new Color(.12f,.48f,.95f,1),new Color(.92f,.67f,.12f,1),new Color(.72f,.75f,.79f,1)};
  for(int n=0;n<9;n++){Car a=new Car();a.x=-130+random.nextFloat()*260;a.z=(random.nextInt(7)-3)*GRID+(random.nextBoolean()?-2.8f:2.8f);a.angle=random.nextBoolean()?90:-90;a.speed=5+random.nextFloat()*5;a.body=new ModelInstance(box(1.8f,.65f,3.5f,c[n%3]));a.roof=new ModelInstance(box(1.4f,.55f,1.5f,new Color(.09f,.13f,.18f,1)));traffic.add(a);}
 }
 private void toggleCar(){
  Vector3 p=carBody.transform.getTranslation(new Vector3());
  if(driving){driving=false;player.set(p.x+2.2f,0,p.z);speed=0;}
  else if(player.dst(p.x,0,p.z)<6){driving=true;player.set(p.x,0,p.z);heading=yaw;speed=0;}
 }
 @Override public void render(){
  float dt=Math.min(Gdx.graphics.getDeltaTime(),1f/20f);update(dt);ScreenUtils.clear(.035f,.055f,.085f,1);Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
  batch.begin(camera);for(ModelInstance i:city)batch.render(i,env);for(Car c:traffic){batch.render(c.body,env);batch.render(c.roof,env);}
  if(driving){batch.render(carBody,env);batch.render(carRoof,env);}else{batch.render(body,env);batch.render(head,env);batch.render(carBody,env);batch.render(carRoof,env);}batch.end();drawHud();
 }
 private void update(float dt){
  time=(time+dt*.035f)%24;float f=moveY,s=moveX;
  if(Gdx.input.isKeyPressed(Input.Keys.W)||Gdx.input.isKeyPressed(Input.Keys.UP))f++;
  if(Gdx.input.isKeyPressed(Input.Keys.S)||Gdx.input.isKeyPressed(Input.Keys.DOWN))f--;
  if(Gdx.input.isKeyPressed(Input.Keys.A)||Gdx.input.isKeyPressed(Input.Keys.LEFT))s--;
  if(Gdx.input.isKeyPressed(Input.Keys.D)||Gdx.input.isKeyPressed(Input.Keys.RIGHT))s++;
  if(Gdx.input.isKeyPressed(Input.Keys.Q))yaw+=dt*1.8f;if(Gdx.input.isKeyPressed(Input.Keys.R))yaw-=dt*1.8f;
  if(driving){if(Math.abs(f)>.01f)speed=MathUtils.clamp(speed+f*dt*22,-10,23);else speed*=Math.max(0,1-dt*1.8f);heading-=s*dt*(1.4f+Math.abs(speed)*.035f);yaw=heading;player.x+=MathUtils.sin(heading)*speed*dt;player.z+=MathUtils.cos(heading)*speed*dt;carBody.transform.setToTranslation(player.x,.65f,player.z).rotate(Vector3.Y,heading*MathUtils.radiansToDegrees);carRoof.transform.setToTranslation(player.x,1.25f,player.z).rotate(Vector3.Y,heading*MathUtils.radiansToDegrees);}
  else{player.x+=(MathUtils.sin(yaw)*f+MathUtils.cos(yaw)*s)*9*dt;player.z+=(MathUtils.cos(yaw)*f-MathUtils.sin(yaw)*s)*9*dt;body.transform.setToTranslation(player.x,.95f,player.z).rotate(Vector3.Y,yaw*MathUtils.radiansToDegrees);head.transform.setToTranslation(player.x,2.02f,player.z);}
  for(Car c:traffic){c.x+=MathUtils.cos(c.angle*MathUtils.degreesToRadians)*c.speed*dt;if(c.x>145)c.x=-145;if(c.x< -145)c.x=145;c.body.transform.setToTranslation(c.x,.58f,c.z).rotate(Vector3.Y,c.angle);c.roof.transform.setToTranslation(c.x,1.12f,c.z).rotate(Vector3.Y,c.angle);}
  updateCamera();
 }
 private void updateCamera(){float d=driving?13:10;camera.position.set(player.x-MathUtils.sin(yaw)*d,driving?6.2f:5.4f,player.z-MathUtils.cos(yaw)*d);target.set(player.x,driving?1.1f:1.35f,player.z);camera.lookAt(target);camera.up.set(Vector3.Y);camera.update();}
 private void drawHud(){
  hud.getProjectionMatrix().setToOrtho2D(0,0,width,height);hud.begin();font.setColor(Color.WHITE);font.draw(hud,"NEON RUSH / PORT SOLARA",22,height-24);font.setColor(new Color(.25f,.9f,1,1));font.draw(hud,String.format("%02d:%02d",(int)time,(int)((time%1)*60)),width-100,height-24);font.setColor(Color.WHITE);font.draw(hud,driving?"DRIVING | left stick: throttle / steer":"ON FOOT | left stick: move | right: look",22,28);font.draw(hud,"Tap action circle / press E near red car",width-330,28);hud.end();
  shapes.setProjectionMatrix(new Matrix4().setToOrtho2D(0,0,width,height));shapes.begin(ShapeRenderer.ShapeType.Line);shapes.setColor(.1f,.85f,1,.55f);shapes.circle(stick?stickX:110,height-(stick?stickY:105),56,32);shapes.setColor(1,1,1,.75f);shapes.circle(width-100,100,52,32);shapes.end();
 }
 @Override public void resize(int w,int h){width=w;height=h;if(camera!=null){camera.viewportWidth=w;camera.viewportHeight=h;camera.update();}}
 @Override public void dispose(){if(batch!=null)batch.dispose();if(hud!=null)hud.dispose();if(font!=null)font.dispose();if(shapes!=null)shapes.dispose();for(Model m:models)m.dispose();}
 private static final class Car{float x,z,angle,speed;ModelInstance body,roof;}
}
