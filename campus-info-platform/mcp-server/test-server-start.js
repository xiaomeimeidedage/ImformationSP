import { spawn } from "child_process";

console.log("正在尝试启动 MCP Server...");

const server = spawn("node", ["index.js"], {
  stdio: ["pipe", "inherit", "inherit"], // 将子进程的输出直接打印到父进程
});

server.on("error", (err) => {
  console.error("无法启动服务器:", err);
});

server.on("exit", (code) => {
  console.log(`服务器退出，代码: ${code}`);
});

// 给它 5 秒钟时间运行，然后杀死它
setTimeout(() => {
  console.log("测试结束，正在停止服务器...");
  server.kill();
}, 5000);
