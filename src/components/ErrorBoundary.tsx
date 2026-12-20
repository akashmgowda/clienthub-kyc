import { Component, type ReactNode } from 'react';
export default class ErrorBoundary extends Component<{children: ReactNode}, {failed: boolean}> {
  state = { failed: false };
  static getDerivedStateFromError() { return { failed: true }; }
  render() {
    if (this.state.failed) return <main className="p-8"><h1>Something went wrong</h1><p>Reload the page to start again.</p><button onClick={() => window.location.reload()}>Reload</button></main>;
    return this.props.children;
  }
}
