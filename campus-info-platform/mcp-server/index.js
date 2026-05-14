import { Server } from "@modelcontextprotocol/sdk/server/index.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { CallToolRequestSchema, ListToolsRequestSchema } from "@modelcontextprotocol/sdk/types.js";
import mysql from "mysql2/promise";

console.error("DEBUG: Starting MCP Server...");

// 1. 配置数据库连接 (基于你的 application.properties)
const pool = mysql.createPool({
  host: "localhost",
  user: "root",
  password: "123456", // 你的数据库密码
  database: "campus_info",
  waitForConnections: true,
  connectionLimit: 10,
  queueLimit: 0,
});

// 2. 创建 MCP 服务器
const server = new Server(
  {
    name: "campus-info-server",
    version: "1.0.0",
  },
  {
    capabilities: {
      tools: {},
    },
  }
);

// 3. 定义工具：告诉 AI 我能做什么
server.setRequestHandler(ListToolsRequestSchema, async () => {
  return {
    tools: [
      {
        name: "query_database",
        description: "执行 SQL 查询以获取校园信息平台的数据库数据。仅用于 SELECT 查询。",
        inputSchema: {
          type: "object",
          properties: {
            sql: {
              type: "string",
              description: "要执行的 SQL 查询语句",
            },
          },
          required: ["sql"],
        },
      },
      {
        name: "get_table_schema",
        description: "获取指定表的结构信息，帮助 AI 理解数据库结构。",
        inputSchema: {
          type: "object",
          properties: {
            tableName: {
              type: "string",
              description: "表名",
            },
          },
          required: ["tableName"],
        },
      },
    ],
  };
});

// 4. 实现工具逻辑：当 AI 调用工具时，我该怎么做
server.setRequestHandler(CallToolRequestSchema, async (request) => {
  try {
    if (request.params.name === "query_database") {
      const sql = request.params.arguments.sql;
      // 安全检查：只允许 SELECT, SHOW, DESCRIBE 语句
      const allowed = ["select", "show", "describe", "desc"];
      const lowerSql = sql.trim().toLowerCase();
      if (!allowed.some(cmd => lowerSql.startsWith(cmd))) {
        throw new Error("为了安全起见，只允许执行 SELECT/SHOW/DESCRIBE 查询");
      }
      const [rows] = await pool.query(sql);
      // 将 BigInt 转换为字符串，以防 JSON 序列化问题
      const safeRows = JSON.parse(JSON.stringify(rows, (key, value) =>
        typeof value === 'bigint' ? value.toString() : value
      ));
      return {
        content: [{ type: "text", text: JSON.stringify(safeRows, null, 2) }],
      };
    }

    if (request.params.name === "get_table_schema") {
      const tableName = request.params.arguments.tableName;
      const [rows] = await pool.query(`DESCRIBE ${tableName}`);
      return {
        content: [{ type: "text", text: JSON.stringify(rows, null, 2) }],
      };
    }

    throw new Error("工具未找到");
  } catch (error) {
    return {
      content: [{ type: "text", text: `错误: ${error.message}` }],
      isError: true,
    };
  }
});

// 5. 启动服务器 (使用标准输入输出与 AI 通信)
const transport = new StdioServerTransport();
await server.connect(transport);
console.error("MCP Server running on stdio");