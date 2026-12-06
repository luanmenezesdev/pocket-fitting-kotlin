const config = new URLSearchParams(location.search);
const scene = document.createElement("a-scene");
scene.setAttribute("vr-mode-ui", "enabled: false");
scene.setAttribute("xr-mode-ui", "enabled: false");
scene.setAttribute("renderer", "alpha: true; antialias: true");
scene.setAttribute("arjs", "sourceType: webcam; debugUIEnabled: false; detectionMode: mono; cameraParametersUrl: camera_para.dat");
const marker = document.createElement("a-marker");
marker.setAttribute("type", "pattern");
marker.setAttribute("url", "patt.hiro");
marker.setAttribute("emitevents", "true");
const bag = document.createElement("a-entity");
const scale = config.get("scale").split(" ").map(Number);
bag.setAttribute("scale", config.get("scale"));
bag.setAttribute("gltf-model", "url(../models/purse-" + Number(config.get("bag")) + ".glb)");
marker.appendChild(bag);

function addLight(type, intensity, color, position) {
    const light = document.createElement("a-light");
    light.setAttribute("type", type);
    light.setAttribute("intensity", intensity);
    light.setAttribute("color", color);
    light.setAttribute("position", position);
    marker.appendChild(light);
}
addLight("ambient", config.get("ambient"), "#eaeaea", "0 0 0");
addLight("directional", config.get("directional"), "#ffffff", "-1 4 5");
scene.appendChild(marker);
const camera = document.createElement("a-entity");
camera.setAttribute("camera", "");
scene.appendChild(camera);

let modelLoaded = false, trackingReady = false, visible = false;
function report() {
    if (modelLoaded && trackingReady) Fitting.state(visible ? "found" : "ready");
}
window.addEventListener("arjs-video-loaded", () => {
    // Marker controls are initialized after camera calibration.
    const timer = setInterval(() => {
        const session = scene.systems.arjs?._arSession;
        if (session?.arContext?.arController) {
            clearInterval(timer);
            trackingReady = true;
            report();
        }
    }, 100);
});
bag.addEventListener("model-loaded", () => { modelLoaded = true; report(); });
marker.addEventListener("markerFound", () => { visible = true; report(); });
marker.addEventListener("markerLost", () => { visible = false; report(); });
window.addEventListener("camera-error", () => Fitting.state("error"));
bag.addEventListener("model-error", () => Fitting.state("error"));
document.addEventListener("webglcontextlost", () => Fitting.state("error"), true);
document.body.appendChild(scene);

let lastX, lastDistance, zoom = 1;
function distance(touches) {
    return Math.hypot(touches[0].clientX - touches[1].clientX, touches[0].clientY - touches[1].clientY);
}
function reset(event) {
    lastX = event.touches[0]?.clientX;
    lastDistance = event.touches.length === 2 ? distance(event.touches) : 0;
}
window.addEventListener("touchstart", reset);
window.addEventListener("touchend", reset);
window.addEventListener("touchcancel", reset);
window.addEventListener("touchmove", event => {
    event.preventDefault();
    if (visible && event.touches.length === 1 && lastX != null) {
        bag.object3D.rotation.y += (event.touches[0].clientX - lastX) * 0.012;
    } else if (visible && event.touches.length === 2 && lastDistance > 0) {
        zoom = Math.min(10, Math.max(0.25, zoom * distance(event.touches) / lastDistance));
        bag.object3D.scale.set(scale[0] * zoom, scale[1] * zoom, scale[2] * zoom);
    }
    reset(event);
}, {passive:false});
