import { useState, useEffect } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function ViewUniversity() {
  const { authFetch } = useAuth();
  const { state } = useLocation();
  const navigate = useNavigate();
  const universityId = state?.universityId;

  const [formData, setFormData] = useState(null);
  const [cityOptions, setCityOptions] = useState([]);
  const [formOptions, setFormOptions] = useState([]);
  const [degreeOptions, setDegreeOptions] = useState([]);
  const [routeOptions, setRouteOptions] = useState([]);

  useEffect(() => {
    if (!universityId) {
      navigate('/catalog');
      return;
    }

    const loadData = async () => {
      try {
        const [uniRes, typesRes, degreesRes, routesRes] = await Promise.all([
          authFetch(`/catalog/item/${universityId}`),
          authFetch('/inp/types'),
          authFetch('/inp/degrees'),
          authFetch('/inp/routes')
        ]);

        if (!uniRes.ok) throw new Error('Ошибка загрузки данных университета');
        const uniData = await uniRes.json();

        if (typesRes.ok) setFormOptions((await typesRes.json()).map(t => ({ id: t, name: t })));
        if (degreesRes.ok) setDegreeOptions((await degreesRes.json()).map(d => ({ id: d, name: d })));
        const routes = routesRes.ok ? await routesRes.json() : [];
        setRouteOptions(routes);

        const citiesRes = await authFetch(`/inp/cities/${encodeURIComponent(uniData.city[0] || 'А')}`);
        const cities = citiesRes.ok ? await citiesRes.json() : [];

        setFormData({
          ...uniData,
          cityId: cities.find(c => c.name === uniData.city)?.id || null,
          uniRoutes: uniData.uniRoutes.map(route => ({
            ...route,
            educationRouteId: route.educationRouteId || null,
            exams: route.exams.map(group =>
              group.map(exam => ({
                ...exam,
                isFree: exam.isFree ?? true
              }))
            )
          }))
        });

        setCityOptions(cities);
      } catch (err) {
        navigate('/catalog');
      }
    };

    loadData();
  }, [authFetch, universityId, navigate]);

  const renderExamGroup = (exams) => {
    const groupedExams = exams.reduce((acc, exam) => {
      if (!acc[exam.subject]) {
        acc[exam.subject] = [];
      }
      acc[exam.subject].push(exam);
      return acc;
    }, {});

    return (
      <div className="exam-group-container">
        {Object.entries(groupedExams).map(([subject, exams]) => (
          <div key={subject} className="exam-card">
            <div className="exam-subject">{subject || 'Не указан'}</div>
            <div className="exam-scores">
              {exams.map((exam, idx) => (
                <div key={idx} className="exam-score">
                  {exam.score || '0'} ({exam.isFree ? 'Бюджет' : 'Контракт'})
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
    );
  };

  const renderRoute = (route, routeIndex) => {
    const routeName = routeOptions.find(r => r.id === route.educationRouteId)?.name || 'Не указано';

    return (
      <div key={routeIndex} className="route-container">
        <div className="form-field">
          <h3>Направление:</h3>
          <div className="readonly-value">{routeName}</div>
        </div>

        <div className="route-params-grid">
          <div className="form-field">
            <h3>Бюджетных мест:</h3>
            <div className="readonly-value">{route.numFreePlaces || '0'}</div>
          </div>
          <div className="form-field">
            <h3>Мест по контракту:</h3>
            <div className="readonly-value">{route.numPaidPlaces || '0'}</div>
          </div>
          <div className="form-field">
            <h3>Проходной балл:</h3>
            <div className="readonly-value">{route.totalExamScore || '0'}</div>
          </div>
          <div className="form-field">
            <h3>Стоимость за семестр:</h3>
            <div className="readonly-value">{route.termBudget || '0'}</div>
          </div>
        </div>

        <div className="form-field">
          <h3>Типы обучения:</h3>
          <div className="readonly-value">
            {route.educationTypes.length > 0
              ? route.educationTypes.join(', ')
              : 'Не указаны'}
          </div>
        </div>

        <div className="form-field">
          <h3>Степени обучения:</h3>
          <div className="readonly-value">
            {route.educationDegrees.length > 0
              ? route.educationDegrees.join(', ')
              : 'Не указаны'}
          </div>
        </div>

        <div className="exams-section">
          <h3>Экзамены</h3>
          {route.exams.map((examGroup, groupIndex) => (
            <div key={groupIndex} className="exam-group-wrapper">
              <h5> #{groupIndex + 1}</h5>
              {renderExamGroup(examGroup)}
            </div>
          ))}
        </div>
      </div>
    );
  };

  if (!formData) return <div className="loading-message">Университет не найден</div>;

  const cityName = cityOptions.find(c => c.id === formData.cityId)?.name || formData.city || 'Не указан';

  return (
    <div className="view-university-container">
      <h1>Просмотр университета</h1>

      <h2>Общая информация</h2>
      <div className="form-grid">
        <div>
          <div className="form-field">
            <h3>Название:</h3>
            <div className="readonly-value">{formData.name}</div>
          </div>
          <div className="form-field">
            <h3>Описание:</h3>
            <div className="readonly-value">{formData.description}</div>
          </div>
          <div className="form-field">
            <h3>Сайт:</h3>
            <a
              href={`https://${formData.website}`}
              target="_blank"
              rel="noopener noreferrer"
              className="profile-link"
            >
              {formData.website}
            </a>
          </div>
          <div className="form-field">
            <h3>Рейтинг:</h3>
            <div className="readonly-value">{formData.ranking}</div>
          </div>

          <div className="form-field">
            <h3>Минимальная стипендия:</h3>
            <div className="readonly-value">{formData.minScholarship}</div>
          </div>

          <div className="form-field">
            <h3>Максимальная стипендия:</h3>
            <div className="readonly-value">{formData.maxScholarship}</div>
          </div>

          <div className="form-field">
            <h3>Город:</h3>
            <div className="readonly-value">{cityName}</div>
          </div>

          <div className="form-field">
            <h3>Баллы за золотую медаль:</h3>
            <div className="readonly-value">{formData.medalScore}</div>
          </div>
        </div>

        <div>
          <div className="form-field">
            <h3>Качество образования:</h3>
            <div className="readonly-value">{formData.educationQuality}</div>
          </div>
          <div className="form-field">
            <h3>Возможности трудоустройства выпускников:</h3>
            <div className="readonly-value">{formData.studentEmployment}</div>
          </div>
          <div className="form-field">
            <h3>Наличие лабораторий и исследовательских центров:</h3>
            <div className="readonly-value">{formData.laboratories}</div>
          </div>
          <div className="form-field">
            <h3>Культурная жизнь университета:</h3>
            <div className="readonly-value">{formData.culture}</div>
          </div>
          <div className="form-field">
            <h3>Спортивная инфраструктура:</h3>
            <div className="readonly-value">{formData.sports}</div>
          </div>

          <div className="checkbox-group">
            <div className="checkbox-item">
              <label>
                <input
                  type="checkbox"
                  checked={formData.ownsDormitory}
                  disabled
                  style={{ marginRight: '5px' }}
                />
                Общежитие
              </label>
            </div>
            <div className="checkbox-item">
              <label>
                <input
                  type="checkbox"
                  checked={formData.ownsWtc}
                  disabled
                  style={{ marginRight: '5px' }}
                />
                ВУЦ
              </label>
            </div>
            <div className="checkbox-item">
              <label>
                <input
                  type="checkbox"
                  checked={formData.isState}
                  disabled
                  style={{ marginRight: '5px' }}
                />
                Государственный
              </label>
            </div>
          </div>
        </div>
      </div>

      <div className="routes-section">
        <h2>Направления</h2>
        {formData.uniRoutes.map((route, index) => renderRoute(route, index))}
      </div>
    </div>
  );
}
