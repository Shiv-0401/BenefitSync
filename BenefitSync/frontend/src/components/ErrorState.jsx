function ErrorState({ message, onRetry }) {
  return (
    <div className="alert alert-danger d-flex flex-column flex-md-row align-items-md-center justify-content-between gap-3" role="alert">
      <div>
        <strong>Something went wrong.</strong>
        <div className="small">{message}</div>
      </div>
      {onRetry && (
        <button className="btn btn-outline-danger btn-sm" onClick={onRetry} type="button">
          Retry
        </button>
      )}
    </div>
  );
}

export default ErrorState;
