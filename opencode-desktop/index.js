export const OceanPlugin = async () => {
  return {
    config: async (config) => {
      if (!config || config.lsp === false) {
        return config;
      }

      const lsp = typeof config.lsp === 'object' && config.lsp !== null ? config.lsp : {};
      if (!lsp.ocean) {
        const command = [process.env.OCEAN_BIN || 'ocean', 'check', '--lsp'];
        const entry = {
          command,
          extensions: ['.oc'],
        };
        if (process.env.OCEAN_SRC) {
          entry.env = { OCEAN_SRC: process.env.OCEAN_SRC };
        }
        lsp.ocean = entry;
      }

      config.lsp = lsp;
      return config;
    },
  };
};

export default OceanPlugin;
