import RFB from "/novnc/core/rfb.js";

const screen = document.querySelector("#screen");
const status = document.querySelector("#status");

const visitor = crypto.randomUUID();
const address = `${location.origin.replace("http", "ws")}/screen?visitor=${visitor}`;
const MAX_TRIES = 5;
const IDLE_LIMIT = 10 * 60 * 1000;

// The free server stops everything on a connection that is 5 minutes old, so start a new one before that.
const RENEW_AFTER = 4 * 60 * 1000;

let tries = 0;
let lastUsed = Date.now();

for (const event of ["pointermove", "pointerdown", "keydown", "wheel"])
  addEventListener(event, () => (lastUsed = Date.now()), { capture: true, passive: true });

function say(text) {
  status.textContent = text;
  status.hidden = text === "";
}

function open() {
  const socket = new WebSocket(address);
  const app = new RFB(screen, socket);
  let busy = false;

  app.scaleViewport = true;
  app.qualityLevel = 8;

  socket.addEventListener("close", (event) => {
    busy = event.code === 4000;
  });

  app.addEventListener("connect", () => {
    tries = 0;
    setTimeout(() => app.disconnect(), RENEW_AFTER);
    waitForWindow(app);
  });

  // Connect to the same app again.
  app.addEventListener("disconnect", () => {
    if (busy) return say("Too many people are using the demo right now. Please try again in a few minutes.");
    if (Date.now() - lastUsed > IDLE_LIMIT) return say("The app stopped because nobody was using it. Reload the page to start again.");
    if (++tries > MAX_TRIES) return say("The connection was lost. Please reload the page.");

    say("Connecting again...");
    setTimeout(open, 1000 * (tries - 1));
  });
}

// The window is black or white until the app has drawn its content, so wait for some colors.
function waitForWindow(app) {
  const check = setInterval(() => {
    const canvas = screen.querySelector("canvas");
    if (!canvas) return clearInterval(check);

    const { width, height } = canvas;
    const middle = canvas.getContext("2d").getImageData(width / 4, height / 4, width / 2, height / 2);
    if (new Set(new Uint32Array(middle.data.buffer)).size < 10) return;

    clearInterval(check);
    say("");
    app.focus();
  }, 500);
}

open();
