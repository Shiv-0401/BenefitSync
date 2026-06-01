function LoadingState({ label = 'Loading benefits data...' }) {
  return (
    <div className="loading-panel" role="status" aria-live="polite">
      <div className="spinner-border text-primary" />
      <span>{label}</span>
    </div>
  );
}

export default LoadingState;
