const webpack = require('webpack');

const port = Number(process.env.PORT || 5000);
const appUrl = process.env.VITE_APP_URL || `http://localhost:${port}`;
const apiBaseUrl = process.env.VITE_API_BASE_URL || 'http://localhost:8000/api';

if (config.devServer) {
  config.devServer.host = '0.0.0.0';
  config.devServer.port = port;
  config.devServer.open = false;
  config.devServer.historyApiFallback = true;
}

config.performance = {
  hints: false,
};

config.plugins = config.plugins || [];
config.plugins.push(
  new webpack.DefinePlugin({
    __FRITZ2_APP_URL__: JSON.stringify(appUrl),
    __FRITZ2_API_BASE_URL__: JSON.stringify(apiBaseUrl),
  }),
);
