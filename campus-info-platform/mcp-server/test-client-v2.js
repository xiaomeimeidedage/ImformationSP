import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StdioClientTransport } from "@modelcontextprotocol/sdk/client/stdio.js";
import path from "path";
import { fileURLToPath } from "url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));

async function main() {
  console.log("正在启动客户端...");
  const scriptPath = path.join(__dirname, "index.js");
  console.log("服务器脚本路径:", scriptPath);

  const transport = new StdioClientTransport({
    command: "node",
    args: [scriptPath],
  });
  
  const client = new Client(
    { name: "test-client", version: "1.0.0" },
    { capabilities: {} }
  );

  console.log("正在连接服务器...");
  
  // Set a timeout for connection
  const connectPromise = client.connect(transport);
  const timeoutPromise = new Promise((_, reject) => 
    setTimeout(() => reject(new Error("连接超时 (5秒) - 请检查服务器日志")), 5000)
  );

  try {
    await Promise.race([connectPromise, timeoutPromise]);
    console.log("✅ 连接成功！");
    
    console.log("正在获取工具列表...");
    const tools = await client.listTools();
    console.log("🛠️ 发现工具:", tools.tools.map(t => t.name).join(", "));
    
    console.log("正在执行测试查询...");
    const result = await client.callTool({
        name: "query_database",
        arguments: { sql: "SELECT 1 as test_connection" }
    });
    console.log("📊 数据库连接测试:", result.content[0].text);
    
  } catch (error) {
    console.error("❌ 发生错误:", error);
  }
  
  process.exit(0);
}

main();
