// Only for the live demo. A desktop app needs a screen, so every visitor gets a
// private virtual one (Xvnc) with the normal app on it, shown in the browser by noVNC.

import { spawn } from "node:child_process";
import { cpSync, mkdtempSync, rmSync } from "node:fs";
import { readFile } from "node:fs/promises";
import { createServer } from "node:http";
import { connect } from "node:net";
import { tmpdir } from "node:os";
import { extname, join, normalize } from "node:path";
import { WebSocketServer } from "ws";

const SCREEN_SIZE = "900x700";
const MAIN_CLASS = "quiz/quiz.Main";
const JAVA_ARGS = ["-Dprism.order=sw", "-Xmx256m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1",
  "--module-path", "/demo/app", "--module", MAIN_CLASS];

const MAX_VISITORS = 4;
const KEEP_AFTER_LEAVING = 60_000;

const TYPES = { ".html": "text/html", ".css": "text/css", ".js": "text/javascript" };
const FOLDERS = { "/novnc/": "node_modules/@novnc/novnc/", "/": "public/" };

const sessions = new Map();
const freeDisplays = [1, 2, 3, 4, 5];

// ----- The app of one visitor -----

function startSession() {
  const display = freeDisplays.shift();
  const folder = mkdtempSync(join(tmpdir(), "demo-"));
  cpSync("/demo/data", join(folder, "data"), { recursive: true });

  const port = 5900 + display;
  const screen = spawn("Xvnc", [`:${display}`, "-geometry", SCREEN_SIZE, "-depth", "24", "-rfbport", port,
    "-localhost", "-SecurityTypes", "None", "-AcceptSetDesktopSize=0"], { stdio: "ignore" });
  const session = { display, folder, port, screen, connections: 0 };

  waitForPort(port).then(() => {
    session.windows = spawn("openbox", ["--config-file", "/demo/web/openbox.xml"], appOptions(session));
    startApp(session);
  });

  return session;
}

function startApp(session) {
  session.app = spawn("java", JAVA_ARGS, appOptions(session));

  // Closing the window ends the app, so open it again.
  session.app.once("exit", () => {
    if (!session.stopped) setTimeout(startApp, 1000, session);
  });
}

function appOptions(session) {
  return {
    cwd: session.folder,
    env: { PATH: process.env.PATH, HOME: session.folder, LANG: "C.UTF-8", DISPLAY: `:${session.display}` },
    stdio: ["ignore", "ignore", "inherit"],
  };
}

function stopSession(id) {
  const session = sessions.get(id);
  sessions.delete(id);
  session.stopped = true;
  session.app?.kill("SIGKILL");
  session.windows?.kill();
  session.screen.once("exit", () => {
    rmSync(session.folder, { recursive: true, force: true });
    freeDisplays.push(session.display);
  });
  session.screen.kill();
}

async function waitForPort(port) {
  for (let i = 0; i < 100; i++) {
    const open = await new Promise((resolve) => {
      const socket = connect(port, "127.0.0.1");
      socket.once("connect", () => { socket.destroy(); resolve(true); });
      socket.once("error", () => resolve(false));
    });
    if (open) return;
    await new Promise((resolve) => setTimeout(resolve, 50));
  }
}

// ----- The web page -----

const server = createServer(async (request, response) => {
  const path = normalize(new URL(request.url, "http://localhost").pathname);
  const prefix = path.startsWith("/novnc/") ? "/novnc/" : "/";
  const file = path === "/" ? "index.html" : path.slice(prefix.length);

  try {
    const content = await readFile(join(import.meta.dirname, FOLDERS[prefix], file));
    response.writeHead(200, { "Content-Type": TYPES[extname(file)] ?? "application/octet-stream" });
    response.end(content);
  } catch {
    response.writeHead(404).end("Not found");
  }
});

// Passes everything between the browser and the visitor's screen.
new WebSocketServer({ server, path: "/screen" }).on("connection", async (browser, request) => {
  const query = new URL(request.url, "http://localhost").searchParams;
  const id = query.get("visitor");

  // The app to go on with is running on another server.
  if (query.has("renew") && !sessions.has(id)) {
    browser.close(4004, "not here");
    return;
  }

  if (!id || (!sessions.has(id) && sessions.size >= MAX_VISITORS)) {
    browser.close(4000, "busy");
    return;
  }

  if (!sessions.has(id)) sessions.set(id, startSession());

  const session = sessions.get(id);
  clearTimeout(session.timeout);
  session.connections++;

  // The visitor may leave while the screen is still starting.
  browser.on("close", () => {
    session.connections--;
    if (session.connections === 0) session.timeout = setTimeout(() => stopSession(id), KEEP_AFTER_LEAVING);
  });

  await waitForPort(session.port);
  if (browser.readyState !== browser.OPEN) return;

  const screen = connect(session.port, "127.0.0.1");
  screen.on("data", (data) => browser.send(data));
  screen.on("close", () => browser.close());
  screen.on("error", () => browser.close());
  browser.on("message", (data) => screen.write(data));
  browser.on("close", () => screen.destroy());
});

server.listen(process.env.PORT ?? 80);
process.on("SIGTERM", () => process.exit());
