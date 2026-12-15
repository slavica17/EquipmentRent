export default function FormField({ label, required, error, className = '', children }) {
  return (
    <label className={`form-field ${className}`}>
      <span className="form-label">
        {label}
        {required && ' *'}
      </span>
      {children}
      {error && <span className="form-error" role="alert">{error}</span>}
    </label>
  )
}