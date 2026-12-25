import RFB from "/novnc/core/rfb.js";

const screen = document.querySelector("#screen");
const status = document.querySelector("#status");

const visitor = crypto.randomUUID();
const address = `${location.origin.replace("http", "ws")}/screen?visitor=${visitor}`;
const MAX_TRIES = 5;
const IDLE_LIMIT = 10 * 60 * 1000;

// The free server closes a connection after 5 minutes and takes new ones for the same app only in the first
// 5 minutes. Changing to a new connection in that time keeps the app open for up to 10 minutes.
const RENEW_AFTER = 140 * 1000;
const RENEW_AGAIN_AFTER = 3000;
const MAX_RENEW_TRIES = 3;

let current = null;
let tries = 0;
let lastUsed = Date.now();

for (const event of ["pointermove", "pointerdown", "keydown", "wheel"])
  addEventListener(event, () => (lastUsed = Date.now()), { capture: true, passive: true });

function say(text) {
  status.textContent = text;
  status.hidden = text === "";
}

// With an old app, the new connection takes its place as soon as it works.
function open(old = null, renewTries = 0) {
  const box = document.createElement("div");
  screen.append(box);

  const socket = new WebSocket(old ? `${address}&renew` : address);
  const app = new RFB(box, socket);
  let connected = false;
  let busy = false;

  app.scaleViewport = true;
  app.qualityLevel = 8;

  socket.addEventListener("close", (event) => {
    busy = event.code === 4000;
  });

  app.addEventListener("connect", () => {
    connected = true;
    current = app;
    tries = 0;
    setTimeout(renew, RENEW_AFTER, app);

    if (old) {
      old.disconnect();
      app.focus();
    } else {
      waitForWindow(app, box);
    }
  });

  app.addEventListener("disconnect", () => {
    box.remove();

    // The new connection reached another server, where this visitor's app is not running.
    if (old && !connected) {
      if (renewTries < MAX_RENEW_TRIES) setTimeout(renew, RENEW_AGAIN_AFTER, old, renewTries);
      return;
    }

    if (current && current !== app) return;

    current = null;
    if (busy) return say("Too many people are using the demo right now. Please try again in a few minutes.");
    if (isIdle()) return say("The app stopped because nobody was using it. Reload the page to start again.");
    if (++tries > MAX_TRIES) return say("The connection was lost. Please reload the page.");

    say("Starting a fresh copy...");
    setTimeout(open, 1000 * tries);
  });
}

function renew(app, tries = 0) {
  if (app !== current) return;

  if (isIdle()) app.disconnect();
  else open(app, tries + 1);
}

function isIdle() {
  return Date.now() - lastUsed > IDLE_LIMIT;
}

// The window is black or white until the app has drawn its content, so wait for some colors.
function waitForWindow(app, box) {
  const check = setInterval(() => {
    const canvas = box.querySelector("canvas");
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
