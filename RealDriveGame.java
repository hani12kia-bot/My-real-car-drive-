package com.realdrive.game;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.*;
import com.badlogic.gdx.graphics.g3d.environment.*;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.*;

public class RealDriveGame extends ApplicationAdapter {
    private PerspectiveCamera camera;
    private ModelBatch batch;
    private Environment environment;
    private ModelBuilder builder;
    private Model groundModel, roadModel, carBodyModel, cabinModel, wheelModel, buildingModel, treeModel;
    private ModelInstance ground, road, carBody, cabin;
    private final Array<ModelInstance> world = new Array<>();
    private final Array<Model> ownedModels = new Array<>();
    private final Vector3 carPos = new Vector3(0, 0.55f, 0);
    private float heading = 0, speed = 0, steer = 0;
    private boolean gas, brake, left, right, cameraMode = false;
    private ShapeRenderer hud;
    private BitmapFont font;
    private int score = 0;
    private float elapsed = 0;

    @Override public void create() {
        batch = new ModelBatch();
        builder = new ModelBuilder();
        hud = new ShapeRenderer();
        font = new BitmapFont();
        environment = new Environment();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, .72f, .72f, .78f, 1f));
        environment.add(new DirectionalLight().set(1f, .96f, .86f, -0.5f, -1f, -0.3f));

        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.near = .1f; camera.far = 450f;

        groundModel = makeBox(220, .2f, 220, new Color(.24f,.43f,.22f,1), true);
        roadModel = makeBox(18, .08f, 220, new Color(.12f,.13f,.15f,1), true);
        carBodyModel = makeBox(2.0f,.62f,3.8f,new Color(.82f,.035f,.025f,1),true);
        cabinModel = makeBox(1.45f,.72f,1.8f,new Color(.08f,.19f,.25f,1),true);
        wheelModel = makeBox(.48f,.58f,.85f,new Color(.025f,.025f,.03f,1),true);
        buildingModel = makeBox(1,1,1,new Color(.55f,.58f,.62f,1),true);
        treeModel = makeBox(.55f,2.4f,.55f,new Color(.16f,.34f,.12f,1),true);

        ground = new ModelInstance(groundModel); ground.transform.setToTranslation(0,-.16f,0);
        road = new ModelInstance(roadModel); road.transform.setToTranslation(0,-.02f,0);
        carBody = new ModelInstance(carBodyModel);
        cabin = new ModelInstance(cabinModel);

        // A small procedural open-world district: blocks, trees, side streets and roadside props.
        for (int z=-90; z<=90; z+=18) {
            for (int side=-1; side<=1; side+=2) {
                float x = side * (15 + MathUtils.random(0,5));
                float h = MathUtils.random(5,17), w = MathUtils.random(5,9), d = MathUtils.random(6,12);
                ModelInstance b = new ModelInstance(buildingModel);
                b.transform.setToTranslation(x, h/2f-.05f, z + MathUtils.random(-4,4)).scale(w,h,d);
                world.add(b);
                for (int t=0;t<3;t++) {
                    ModelInstance tree = new ModelInstance(treeModel);
                    tree.transform.setToTranslation(side*(10.5f+MathUtils.random(0,2)),1.15f,z+MathUtils.random(-8,8));
                    world.add(tree);
                }
            }
        }
        // Distant hills around the map.
        for (int i=0;i<24;i++) {
            float a = i*MathUtils.PI2/24f, r=100;
            ModelInstance hill = new ModelInstance(buildingModel);
            float h=MathUtils.random(12,28);
            hill.transform.setToTranslation(MathUtils.cos(a)*r,h/2f-1,MathUtils.sin(a)*r).scale(18,h,22);
            world.add(hill);
        }
    }

    private Model makeBox(float x,float y,float z, Color color, boolean lighting) {
        Material m = new Material(ColorAttribute.createDiffuse(color));
        Model model = builder.createBox(x,y,z,m, VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal);
        ownedModels.add(model);
        return model;
    }

    @Override public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), .033f);
        elapsed += dt;
        readControls();
        updateCar(dt);
        updateCamera();
        Gdx.gl.glViewport(0,0,Gdx.graphics.getWidth(),Gdx.graphics.getHeight());
        Gdx.gl.glClearColor(.48f,.70f,.88f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

        batch.begin(camera);
        batch.render(ground,environment);
        batch.render(road,environment);
        for (ModelInstance obj: world) batch.render(obj,environment);
        drawCarWheels();
        batch.render(carBody,environment);
        batch.render(cabin,environment);
        batch.end();
        drawHud();
    }

    private void readControls() {
        gas=brake=left=right=false;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) gas=true;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) brake=true;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) left=true;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) right=true;
        if (Gdx.input.isTouched()) {
            float x=Gdx.input.getX(), y=Gdx.graphics.getHeight()-Gdx.input.getY();
            float w=Gdx.graphics.getWidth(), h=Gdx.graphics.getHeight();
            if (y < h*.48f) {
                if (x < w*.28f) left=true;
                else if (x < w*.48f) right=true;
                else if (x > w*.72f) gas=true;
                else brake=true;
            } else if (x > w*.82f && y > h*.78f) cameraMode=true;
        }
    }

    private void updateCar(float dt) {
        if (gas) speed += 13f*dt;
        else speed -= 2.2f*dt;
        if (brake) speed -= 20f*dt;
        speed = MathUtils.clamp(speed,-8,42);
        float turn = (left?1:0) - (right?1:0);
        float grip = .35f + Math.min(Math.abs(speed)/18f,1f);
        heading += turn * 1.65f * grip * dt * (speed>=0?1:-1);
        float rad=MathUtils.degreesToRadians*heading;
        carPos.x += MathUtils.sin(rad)*speed*dt;
        carPos.z -= MathUtils.cos(rad)*speed*dt;
        // Keep the player in the drivable district; grass slows the car.
        if (Math.abs(carPos.x)>8.2f) speed *= Math.max(0,1-1.8f*dt);
        carPos.x=MathUtils.clamp(carPos.x,-45,45);
        carPos.z=MathUtils.clamp(carPos.z,-100,100);
        if (Math.abs(speed)>25) score += (int)(dt*10);
        carBody.transform.setToTranslation(carPos).rotate(Vector3.Y,heading);
        cabin.transform.setToTranslation(carPos.x,carPos.y+.62f,carPos.z-.18f).rotate(Vector3.Y,heading);
    }

    private void drawCarWheels() {
        float r=MathUtils.degreesToRadians*heading;
        Vector3[] offsets={new Vector3(-.95f,-.02f,1.1f),new Vector3(.95f,-.02f,1.1f),
            new Vector3(-.95f,-.02f,-1.1f),new Vector3(.95f,-.02f,-1.1f)};
        for(Vector3 o:offsets) {
            o.rotate(Vector3.Y,heading).add(carPos);
            ModelInstance wheel=new ModelInstance(wheelModel);
            wheel.transform.setToTranslation(o);
            batch.render(wheel,environment);
        }
    }

    private void updateCamera() {
        float rad=MathUtils.degreesToRadians*heading;
        Vector3 behind=new Vector3(-MathUtils.sin(rad)*9, cameraMode?2.0f:5.2f, MathUtils.cos(rad)*9);
        camera.position.set(carPos).add(behind);
        camera.lookAt(carPos.x,carPos.y+.5f,carPos.z);
        camera.up.set(Vector3.Y);
        camera.fieldOfView= cameraMode?78:67;
        camera.update();
    }

    private void drawHud() {
        float w=Gdx.graphics.getWidth(), h=Gdx.graphics.getHeight();
        hud.begin(ShapeRenderer.ShapeType.Filled);
        hud.setColor(0,0,0,.48f); hud.rect(12,h-72,190,58);
        hud.setColor(.08f,.08f,.08f,.65f);
        hud.rect(12,12,w*.48f,74); hud.rect(w*.68f,12,w*.30f,100);
        hud.end();
        hud.begin(ShapeRenderer.ShapeType.Line);
        hud.setColor(Color.WHITE);
        hud.rect(12,12,w*.48f,74); hud.rect(w*.68f,12,w*.30f,100);
        hud.end();
        font.setColor(Color.WHITE);
        hudText("REAL DRIVE  |  FREE ROAM",22,h-25);
        hudText("SPEED  "+(int)(Math.abs(speed)*3.6f)+" KM/H",22,h-51);
        hudText("◀ STEER       STEER ▶",25,55);
        hudText("BRAKE",w*.70f,55); hudText("ACCELERATE",w*.82f,55);
        hudText("DISTRICT ROAD  •  SCORE "+score,w*.42f,h-25);
        hudText("Hold buttons to drive",w*.42f,28);
    }
    private void hudText(String s,float x,float y) {
        // ShapeRenderer has ended; use SpriteBatch for text in a tiny helper.
        if (textBatch==null) textBatch=new com.badlogic.gdx.graphics.g2d.SpriteBatch();
        textBatch.begin(); font.draw(textBatch,s,x,y); textBatch.end();
    }
    private com.badlogic.gdx.graphics.g2d.SpriteBatch textBatch;

    @Override public void resize(int width,int height) {
        if(camera!=null){camera.viewportWidth=width;camera.viewportHeight=height;camera.update();}
    }
    @Override public void dispose() {
        batch.dispose(); hud.dispose(); font.dispose();
        if(textBatch!=null) textBatch.dispose();
        for(Model m:ownedModels) m.dispose();
    }
}
