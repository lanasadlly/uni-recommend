export default function UniElement({ university, weight }) {
  return (
    <div className="uni-card">
      <div className="uni-header">
        <h3 className="uni-title">{university.name}</h3>
        {weight !== undefined && (
          <div className="uni-rating">{weight.toFixed(2)}</div>
        )}
      </div>

      <div className="uni-content">
        <div className="uni-left">
          <div className="uni-info">
            <span className="info-label">Город:</span>
            <span>{university.city}</span>
          </div>
          <div className="uni-info">
            <span className="info-label">Сайт:</span>
            <a
              href={`https://${university.website}`}
              target="_blank"
              rel="noopener noreferrer"
              className="profile-link"
            >
              {university.website}
            </a>
          </div>
          <div className="uni-info">
            <span className="info-label">Стипендия:</span>
            <span>{university.minScholarship} - {university.maxScholarship}</span>
          </div>
        </div>

        <div className="uni-right">
          <div className="uni-features">
            <label className="checkbox-item" style={{ pointerEvents: 'none' }}>
              <input
                type="checkbox"
                checked={university.ownsDormitory}
                readOnly
                style={{ cursor: 'default' }}
              />
              <span>Общежитие</span>
            </label>
            <label className="checkbox-item" style={{ pointerEvents: 'none' }}>
              <input
                type="checkbox"
                checked={university.ownsWtc}
                readOnly
                style={{ cursor: 'default' }}
              />
              <span>ВУЦ</span>
            </label>
            <label className="checkbox-item" style={{ pointerEvents: 'none' }}>
              <input
                type="checkbox"
                checked={university.isState}
                readOnly
                style={{ cursor: 'default' }}
              />
              <span>Государственный</span>
            </label>
          </div>
        </div>
      </div>
    </div>
  );
}
