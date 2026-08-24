interface Props {
  size?: number;
  label?: string;
}

export function LoadingSpinner({ size = 32, label = 'Loading…' }: Props) {
  return (
    <div className="spinner-wrapper">
      <div
        className="spinner"
        style={{ width: size, height: size }}
        role="status"
        aria-label={label}
      />
      {label && <span className="spinner-label">{label}</span>}
    </div>
  );
}

export function LoadingRow({ cols }: { cols: number }) {
  return (
    <tr>
      <td colSpan={cols} style={{ textAlign: 'center', padding: '2rem 0' }}>
        <LoadingSpinner size={24} label="" />
      </td>
    </tr>
  );
}
