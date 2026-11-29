import * as vscode from 'vscode';
import {
  Executable,
  LanguageClient,
  LanguageClientOptions,
  ServerOptions,
} from 'vscode-languageclient/node';

let client: LanguageClient | undefined;
let outputChannel: vscode.OutputChannel | undefined;

function buildEnv(config: vscode.WorkspaceConfiguration): NodeJS.ProcessEnv {
  const env: NodeJS.ProcessEnv = { ...process.env };
  const oceanSrc = config.get<string>('oceanSrc', '').trim();
  if (oceanSrc.length > 0) {
    env.OCEAN_SRC = oceanSrc;
  }
  const extraEnv = config.get<Record<string, string>>('env', {});
  for (const [key, value] of Object.entries(extraEnv)) {
    if (typeof value === 'string') {
      env[key] = value;
    }
  }
  return env;
}

async function stopClient(): Promise<void> {
  if (!client) {
    return;
  }
  const active = client;
  client = undefined;
  try {
    await active.stop();
  } catch (err) {
    outputChannel?.appendLine(`Error stopping Ocean LSP: ${String(err)}`);
  }
}

async function startClient(context: vscode.ExtensionContext): Promise<void> {
  const config = vscode.workspace.getConfiguration('ocean.lsp');
  if (!config.get<boolean>('enabled', true)) {
    return;
  }

  const command = config.get<string>('path', 'ocean').trim() || 'ocean';
  const args = config.get<string[]>('args', ['check', '--lsp']);
  const env = buildEnv(config);

  if (!outputChannel) {
    outputChannel = vscode.window.createOutputChannel('Ocean LSP');
    context.subscriptions.push(outputChannel);
  }

  const executable: Executable = {
    command,
    args,
    options: { env },
  };

  const serverOptions: ServerOptions = {
    run: executable,
    debug: executable,
  };

  const clientOptions: LanguageClientOptions = {
    documentSelector: [{ scheme: 'file', language: 'ocean' }],
    outputChannel,
    synchronize: {
      fileEvents: vscode.workspace.createFileSystemWatcher('**/*.{oc,mod}'),
    },
  };

  const nextClient = new LanguageClient(
    'ocean-lsp',
    'Ocean Language Server',
    serverOptions,
    clientOptions,
  );
  client = nextClient;

  try {
    await nextClient.start();
  } catch (err) {
    if (client === nextClient) {
      client = undefined;
    }
    const message = err instanceof Error ? err.message : String(err);
    outputChannel.appendLine(`Failed to start Ocean LSP (${command} ${args.join(' ')}): ${message}`);
    void vscode.window.showErrorMessage(
      `Failed to start Ocean Language Server (${command}). Ensure 'ocean' is on your PATH or configure 'ocean.lsp.path'.`,
    );
  }
}

async function restartClient(context: vscode.ExtensionContext): Promise<void> {
  await stopClient();
  await startClient(context);
}

export async function activate(context: vscode.ExtensionContext): Promise<void> {
  context.subscriptions.push(
    vscode.commands.registerCommand('ocean.restartLsp', async () => {
      await restartClient(context);
    }),
    vscode.workspace.onDidChangeConfiguration(async (event) => {
      if (event.affectsConfiguration('ocean.lsp')) {
        await restartClient(context);
      }
    }),
  );

  await startClient(context);
}

export async function deactivate(): Promise<void> {
  await stopClient();
}
