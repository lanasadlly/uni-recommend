import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import MultiSelect from '../components/MultiSelect';

export default function CreateUniversity() {
  const { authFetch } = useAuth();
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    name: "Новый университет",
    description: "Описание университета",
    website: "https://example.com",
    ranking: 1,
    medalScore: 1,
    ownsDormitory: true,
    ownsWtc: true,
    isState: true,
    minScholarship: 1000,
    maxScholarship: 5000,
    educationQuality: 5,
    studentEmployment: 5,
    laboratories: 5,
    culture: 5,
    sports: 5,
    cityId: null,
    uniRoutes: [
      {
        numFreePlaces: 10,
        numPaidPlaces: 10,
        totalExamScore: 200,
        termBudget: 100000,
        educationRouteId: null,
        educationTypes: [],
        educationDegrees: [],
        exams: [[{ subject: "Математика", score: 80, isFree: true }]]
      }
    ]
  });

  const [cityOptions, setCityOptions] = useState([]);
  const [cityInput, setCityInput] = useState('');
  const [formOptions, setFormOptions] = useState([]);
  const [degreeOptions, setDegreeOptions] = useState([]);
  const [routeOptions, setRouteOptions] = useState([]);
  const [subjectOptions, setSubjectOptions] = useState(['Математика', 'Физика']);

  const validateNumber = (value, min, max) => {
    if (value === '') return '';
    if (value === '0') return '';
    const num = parseInt(value);
    if (isNaN(num)) return '';
    if (num < min) return min;
    if (num > max) return max;
    return num;
  };

  const validateScore = (value) => {
    if (value === '') return '';
    if (value === '0') return '';
    const num = parseInt(value);
    if (isNaN(num)) return '';
    if (num < 1) return 1;
    if (num > 100) return 100;
    return num;
  };

  const validateInputLength = (value, maxLength) => {
    return value.length > maxLength ? value.substring(0, maxLength) : value;
  };

  useEffect(() => {
    const loadInitialData = async () => {
      try {
        const [typesRes, degreesRes, routesRes, subjectsRes] = await Promise.all([
          authFetch('/inp/types'),
          authFetch('/inp/degrees'),
          authFetch('/inp/routes'),
          authFetch('/inp/subjects')
        ]);

        if (typesRes.ok) setFormOptions((await typesRes.json()).map(t => ({ id: t, name: t })));
        if (degreesRes.ok) setDegreeOptions((await degreesRes.json()).map(d => ({ id: d, name: d })));
        if (subjectsRes.ok) setSubjectOptions(await subjectsRes.json());
        const routes = routesRes.ok ? await routesRes.json() : [];
        setRouteOptions(routes);
      } catch (err) {
        console.error('Ошибка загрузки данных:', err);
      }
    };

    loadInitialData();
  }, [authFetch]);

  const loadCities = async (input) => {
    try {
      if (!input) return;
      const firstLetter = input[0];
      const res = await authFetch(`/inp/cities/${encodeURIComponent(firstLetter)}`);
      if (res.ok) {
        const cities = await res.json();
        setCityOptions(cities);
      }
    } catch {
      setCityOptions([]);
    }
  };

  const handleCityInputChange = (e) => {
    const value = e.target.value;
    setCityInput(value);
    loadCities(value);
  };

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    let processedValue = value;

    if (type === 'text') {
      if (name === 'name' || name === 'website') {
        processedValue = validateInputLength(value, 255);
      }
    } else if (type === 'number') {
      if (name === 'medalScore' || name === 'educationQuality' ||
          name === 'studentEmployment' || name === 'laboratories' ||
          name === 'culture' || name === 'sports') {
        processedValue = validateNumber(value, 1, 10);
      } else if (name === 'ranking' || name === 'minScholarship' ||
                 name === 'maxScholarship') {
        processedValue = validateNumber(value, 1, 2147483647);
      }
    }

    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : processedValue
    }));
  };

  const handleRouteChange = (routeIndex, field, value) => {
    setFormData(prev => ({
      ...prev,
      uniRoutes: prev.uniRoutes.map((route, idx) =>
        idx === routeIndex ? {
          ...route,
          [field]: field === 'educationRouteId'
            ? value === '' ? null : Number(value)
            : field === 'numFreePlaces' || field === 'numPaidPlaces' ||
              field === 'totalExamScore' || field === 'termBudget'
              ? validateNumber(value, 1, 2147483647)
              : value
        } : route
      )
    }));
  };

  const handleExamChange = (routeIndex, groupIndex, examIndex, field, value) => {
    setFormData(prev => {
      const updatedRoutes = [...prev.uniRoutes];
      const updatedExams = [...updatedRoutes[routeIndex].exams];
      const updatedGroup = [...updatedExams[groupIndex]];

      updatedGroup[examIndex] = {
        ...updatedGroup[examIndex],
        [field]: field === 'score' ? validateScore(value) : value
      };

      updatedExams[groupIndex] = updatedGroup;
      updatedRoutes[routeIndex] = {
        ...updatedRoutes[routeIndex],
        exams: updatedExams
      };
      return { ...prev, uniRoutes: updatedRoutes };
    });
  };

  const addNewRoute = () => {
    setFormData(prev => ({
      ...prev,
      uniRoutes: [
        ...prev.uniRoutes,
        {
          numFreePlaces: 0,
          numPaidPlaces: 0,
          totalExamScore: 0,
          termBudget: 0,
          educationRouteId: null,
          educationTypes: [],
          educationDegrees: [],
          exams: [[{ subject: subjectOptions[0] || "Математика", score: 80, isFree: true }]]
        }
      ]
    }));
  };

  const removeRoute = (routeIndex) => {
    setFormData(prev => ({
      ...prev,
      uniRoutes: prev.uniRoutes.filter((_, i) => i !== routeIndex)
    }));
  };

  const addExamGroup = (routeIndex) => {
    setFormData(prev => {
      const updatedRoutes = [...prev.uniRoutes];
      updatedRoutes[routeIndex] = {
        ...updatedRoutes[routeIndex],
        exams: [
          ...updatedRoutes[routeIndex].exams,
          [{ subject: subjectOptions[0] || "Математика", score: 80, isFree: true }]
        ]
      };
      return { ...prev, uniRoutes: updatedRoutes };
    });
  };

  const removeExamGroup = (routeIndex, groupIndex) => {
    setFormData(prev => {
      const updatedRoutes = [...prev.uniRoutes];
      const updatedExams = [...updatedRoutes[routeIndex].exams];
      updatedExams.splice(groupIndex, 1);
      updatedRoutes[routeIndex] = {
        ...updatedRoutes[routeIndex],
        exams: updatedExams
      };
      return { ...prev, uniRoutes: updatedRoutes };
    });
  };

  const addExamToGroup = (routeIndex, groupIndex) => {
    setFormData(prev => {
      const updatedRoutes = [...prev.uniRoutes];
      const updatedExams = [...updatedRoutes[routeIndex].exams];
      const updatedGroup = [...updatedExams[groupIndex], {
        subject: subjectOptions[0] || "Математика",
        score: 80,
        isFree: true
      }];
      updatedExams[groupIndex] = updatedGroup;
      updatedRoutes[routeIndex] = {
        ...updatedRoutes[routeIndex],
        exams: updatedExams
      };
      return { ...prev, uniRoutes: updatedRoutes };
    });
  };

  const removeExamFromGroup = (routeIndex, groupIndex, examIndex) => {
    setFormData(prev => {
      const updatedRoutes = [...prev.uniRoutes];
      const updatedExams = [...updatedRoutes[routeIndex].exams];
      const updatedGroup = [...updatedExams[groupIndex]];
      updatedGroup.splice(examIndex, 1);
      updatedExams[groupIndex] = updatedGroup;
      updatedRoutes[routeIndex] = {
        ...updatedRoutes[routeIndex],
        exams: updatedExams
      };
      return { ...prev, uniRoutes: updatedRoutes };
    });
  };

  const renderRoute = (route, routeIndex) => (
    <div key={routeIndex} className="route-container">
      <button
        className="remove-button"
        onClick={() => removeRoute(routeIndex)}
      >
        ×
      </button>

      <div className="form-field">
        <h3>Направление:</h3>
        <select
          value={route.educationRouteId ?? ''}
          onChange={(e) => {
            const selectedRoute = routeOptions.find(r => r.id === Number(e.target.value));
            handleRouteChange(routeIndex, 'educationRouteId', selectedRoute?.id || null);
          }}
        >
          <option value="">Выберите направление</option>
          {routeOptions.map(routeOption => (
            <option key={routeOption.id} value={routeOption.id}>
              {routeOption.name}
            </option>
          ))}
        </select>
      </div>

      <div className="route-params-grid">
        <div className="form-field">
          <h3>Бюджетных мест:</h3>
          <input
            type="number"
            value={route.numFreePlaces || ''}
            onChange={(e) => handleRouteChange(routeIndex, 'numFreePlaces', e.target.value)}
          />
        </div>
        <div className="form-field">
          <h3>Мест по контракту:</h3>
          <input
            type="number"
            value={route.numPaidPlaces || ''}
            onChange={(e) => handleRouteChange(routeIndex, 'numPaidPlaces', e.target.value)}
          />
        </div>
        <div className="form-field">
          <h3>Проходной балл:</h3>
          <input
            type="number"
            value={route.totalExamScore || ''}
            onChange={(e) => handleRouteChange(routeIndex, 'totalExamScore', e.target.value)}
          />
        </div>
        <div className="form-field">
          <h3>Стоимость за семестр:</h3>
          <input
            type="number"
            value={route.termBudget || ''}
            onChange={(e) => handleRouteChange(routeIndex, 'termBudget', e.target.value)}
          />
        </div>
      </div>

      <div className="form-field">
        <h3>Типы обучения:</h3>
        <MultiSelect
          options={formOptions}
          selectedItems={route.educationTypes.map(et => ({ id: et, name: et }))}
          onSelectChange={(selected) => handleRouteChange(
            routeIndex,
            'educationTypes',
            [...route.educationTypes, selected.name]
          )}
          onRemoveItem={(removed) => handleRouteChange(
            routeIndex,
            'educationTypes',
            route.educationTypes.filter(et => et !== removed.name)
          )}
        />
      </div>

      <div className="form-field">
        <h3>Степени обучения:</h3>
        <MultiSelect
          options={degreeOptions}
          selectedItems={route.educationDegrees.map(et => ({ id: et, name: et }))}
          onSelectChange={(selected) => handleRouteChange(
            routeIndex,
            'educationDegrees',
            [...route.educationDegrees, selected.name]
          )}
          onRemoveItem={(removed) => handleRouteChange(
            routeIndex,
            'educationDegrees',
            route.educationDegrees.filter(et => et !== removed.name)
          )}
        />
      </div>

      <div className="exams-section">
        <div className="exams-header">
          <h5>Экзамены</h5>
          <button
            type="button"
            className="add-button"
            onClick={() => addExamGroup(routeIndex)}
          >
            Добавить
          </button>
        </div>

        {route.exams.map((examGroup, groupIndex) => (
          <div key={groupIndex} className="exam-group">
            <button
              type="button"
              className="remove-button"
              onClick={() => removeExamGroup(routeIndex, groupIndex)}
            >
              ×
            </button>

            <div className="exams-list">
              {examGroup.map((exam, examIndex) => (
                <div key={examIndex} className="exam-item">
                  <button
                    type="button"
                    className="remove-button"
                    onClick={() => removeExamFromGroup(routeIndex, groupIndex, examIndex)}
                  >
                    ×
                  </button>

                  <div className="exam-field">
                    <h3>Предмет: </h3>
                    <select
                      value={exam.subject}
                      onChange={(e) => handleExamChange(routeIndex, groupIndex, examIndex, 'subject', e.target.value)}
                    >
                      {subjectOptions.map(subj => (
                        <option key={subj} value={subj}>{subj}</option>
                      ))}
                    </select>
                  </div>
                  <div className="exam-field">
                    <h3>Балл: </h3>
                    <input
                      type="number"
                      min="1"
                      max="100"
                      value={exam.score}
                      onChange={(e) => handleExamChange(routeIndex, groupIndex, examIndex, 'score', e.target.value)}
                    />
                  </div>
                  <div className="checkbox-item">
                    <h3>
                      <input
                        type="checkbox"
                        checked={exam.isFree}
                        onChange={(e) => handleExamChange(routeIndex, groupIndex, examIndex, 'isFree', e.target.checked)}
                        style={{ marginRight: '5px' }}
                      />
                      Бюджет
                    </h3>
                  </div>
                </div>
              ))}
              <button
                type="button"
                className="add-button"
                onClick={() => addExamToGroup(routeIndex, groupIndex)}
              >
                Добавить
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const requestData = {
        name: formData.name,
        description: formData.description,
        website: formData.website,
        ranking: Number(formData.ranking),
        medalScore: Number(formData.medalScore),
        ownsDormitory: formData.ownsDormitory,
        ownsWtc: formData.ownsWtc,
        isState: formData.isState,
        minScholarship: Number(formData.minScholarship),
        maxScholarship: Number(formData.maxScholarship),
        educationQuality: Number(formData.educationQuality),
        studentEmployment: Number(formData.studentEmployment),
        laboratories: Number(formData.laboratories),
        culture: Number(formData.culture),
        sports: Number(formData.sports),
        cityId: Number(formData.cityId),
        uniRoutes: formData.uniRoutes.map(route => ({
          ...route,
          educationRouteId: route.educationRouteId !== null
            ? Number(route.educationRouteId)
            : null,
          numFreePlaces: Number(route.numFreePlaces),
          numPaidPlaces: Number(route.numPaidPlaces),
          totalExamScore: Number(route.totalExamScore),
          termBudget: Number(route.termBudget),
          exams: route.exams.map(group =>
            group.map(exam => ({
              subject: exam.subject,
              score: exam.score,
              isFree: exam.isFree
            }))
          )
        }))
      };

      const response = await authFetch('/uni', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(requestData)
      });

      if (response.ok) {
        alert('Университет создан');
        navigate('/catalog');
      } else {
        const errorData = await response.json();
        throw new Error(errorData.message || `Ошибка сервера: ${response.status}`);
      }
    } catch (err) {
      alert('Университет НЕ создан');
    } finally {
    }
  };

  return (
    <div className="update-university-container">
      <h1>Создание нового университета</h1>

      <h2>Общая информация</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          <div>
            <div className="form-field">
              <h3>Название:</h3>
              <input
                type="text"
                name="name"
                value={formData.name}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Описание:</h3>
              <input
                type="text"
                name="description"
                value={formData.description}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Сайт:</h3>
              <input
                type="text"
                name="website"
                value={formData.website}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Рейтинг:</h3>
              <input
                type="number"
                name="ranking"
                value={formData.ranking}
                onChange={handleChange}
              />
            </div>

            <div className="form-field">
              <h3>Минимальная стипендия:</h3>
              <input
                type="number"
                name="minScholarship"
                value={formData.minScholarship}
                onChange={handleChange}
              />
            </div>

            <div className="form-field">
              <h3>Максимальная стипендия:</h3>
              <input
                type="number"
                name="maxScholarship"
                value={formData.maxScholarship}
                onChange={handleChange}
              />
            </div>

            <div className="form-field">
              <h3>Город:</h3>
              <div className="city-select-container">
                <input
                  type="text"
                  placeholder="Начните вводить город"
                  value={cityInput}
                  onChange={handleCityInputChange}
                />
                {cityOptions.length > 0 && (
                  <select
                    value={formData.cityId || ''}
                    onChange={(e) => handleChange({
                      target: {
                        name: 'cityId',
                        value: e.target.value === '' ? null : Number(e.target.value)
                      }
                    })}
                  >
                    <option value="">Выберите город</option>
                    {cityOptions.map(city => (
                      <option key={city.id} value={city.id}>
                        {city.name}
                      </option>
                    ))}
                  </select>
                )}
              </div>
            </div>

            <div className="form-field">
              <h3>Баллы за золотую медаль:</h3>
              <input
                type="number"
                name="medalScore"
                min="1"
                max="10"
                value={formData.medalScore}
                onChange={handleChange}
              />
            </div>
          </div>

          <div>
            <div className="form-field">
              <h3>Качество образования:</h3>
              <input
                type="number"
                name="educationQuality"
                min="1"
                max="10"
                value={formData.educationQuality}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Возможности трудоустройства выпускников:</h3>
              <input
                type="number"
                name="studentEmployment"
                min="1"
                max="10"
                value={formData.studentEmployment}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Наличие лабораторий и исследовательских центров:</h3>
              <input
                type="number"
                name="laboratories"
                min="1"
                max="10"
                value={formData.laboratories}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Культурная жизнь университета:</h3>
              <input
                type="number"
                name="culture"
                min="1"
                max="10"
                value={formData.culture}
                onChange={handleChange}
              />
            </div>
            <div className="form-field">
              <h3>Спортивная инфраструктура:</h3>
              <input
                type="number"
                name="sports"
                min="1"
                max="10"
                value={formData.sports}
                onChange={handleChange}
              />
            </div>

            <div className="checkbox-group">
              <div className="checkbox-item">
                <input
                  type="checkbox"
                  name="ownsDormitory"
                  checked={formData.ownsDormitory}
                  onChange={handleChange}
                  style={{ marginRight: '5px' }}
                />
                <h3>Общежитие</h3>
              </div>
              <div className="checkbox-item">
                <input
                  type="checkbox"
                  name="ownsWtc"
                  checked={formData.ownsWtc}
                  onChange={handleChange}
                  style={{ marginRight: '5px' }}
                />
                <h3>ВУЦ</h3>
              </div>
              <div className="checkbox-item">
                <input
                  type="checkbox"
                  name="isState"
                  checked={formData.isState}
                  onChange={handleChange}
                  style={{ marginRight: '5px' }}
                />
                <h3>Государственный</h3>
              </div>
            </div>
          </div>
        </div>

        <div className="routes-section">
          <h2>Направления</h2>
          <div className="routes-header">
            <button
              type="button"
              className="add-button"
              onClick={addNewRoute}
            >
              Добавить направление
            </button>
          </div>
          {formData.uniRoutes.map((route, index) => renderRoute(route, index))}
        </div>

        <div className="submit-button-container">
          <button
            type="submit"
            className="save-button"
          >
            Создать университет
          </button>
        </div>
      </form>
    </div>
  );
}
