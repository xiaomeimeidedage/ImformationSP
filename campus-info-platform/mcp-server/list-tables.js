import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StdioClientTransport } from "@modelcontextprotocol/sdk/client/stdio.js";
import path from "path";
import { fileURLToPath } from "url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));

async function main() {
  const transport = new StdioClientTransport({
    command: "node",
    args: [path.join(__dirname, "index.js")],
  });

  const client = new Client(
    { name: "table-lister", version: "1.0.0" },
    { capabilities: {} }
  );

  await client.connect(transport);

  try {
    const result = await client.callTool({
      name: "query_database",
      arguments: { sql: "SHOW TABLES" },
    });
    const tables = JSON.parse(result.content[0].text);
    console.log("Found tables:");
    tables.forEach(row => {
        console.log("- " + Object.values(row)[0]);
    });
  } catch (error) {
    console.error("Error:", error);
  }

  process.exit(0);
}

main();
