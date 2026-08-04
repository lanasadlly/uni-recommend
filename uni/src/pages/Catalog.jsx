import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import UniElement from '../components/UniElement.jsx';

export default function Catalog() {
  const navigate = useNavigate();
  const { authFetch, user } = useAuth();
  const [sequence, setSequence] = useState([]);
  const [universities, setUniversities] = useState([]);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const [error, setError] = useState('');
  const [weights, setWeights] = useState({});
  const [ignoreCr, setIgnoreCr] = useState(false);
  const [routeOptions, setRouteOptions] = useState([]);
  const [cityOptions, setCityOptions] = useState([]);
  const [cityInput, setCityInput] = useState('');
  const [features, setFeatures] = useState([]);
  const [sortOption, setSortOption] = useState('none');
  const [showFilters, setShowFilters] = useState(false);

  const [filterParams, setFilterParams] = useState({
    city: null,
    maxRanking: null,
    route: null,
    ownsDormitory: false,
    ownsWtc: false,
    isState: false,
    needStarred: false
  });

  const pageSize = 5;
  const initialLoaded = useRef(false);

  const handleAddUniversityClick = () => {
    navigate('/testnew');
  };

  const handleUpdUniversityClick = (university) => {
    navigate('/testupd', { state: { universityId: university.id } });
  };

  const handleViewUniversityClick = (university) => {
    navigate('/testview', { state: { universityId: university.id } });
  };

  useEffect(() => {
    const loadInitialData = async () => {
      try {
        const [routesRes, featuresRes] = await Promise.all([
          authFetch('/inp/routes'),
          authFetch('/inp/features')
        ]);

        if (routesRes.ok) setRouteOptions(await routesRes.json());
        if (featuresRes.ok) setFeatures(await featuresRes.json());

        await handleSubmit({ preventDefault: () => {} });
      } catch (error) {
        console.error('Ошибка загрузки данных:', error);
      }
    };

    if (!initialLoaded.current) {
      initialLoaded.current = true;
      loadInitialData();
    }
  }, [authFetch]);

  const loadCities = async (firstLetter) => {
    try {
      if (!firstLetter) return;
      const res = await authFetch(`/inp/cities/${encodeURIComponent(firstLetter)}`);
      if (res.ok) {
        setCityOptions(await res.json());
      }
    } catch (err) {
      console.error('Ошибка загрузки городов:', err);
      setCityOptions([]);
    }
  };

  const handleCityInputChange = (e) => {
    const value = e.target.value;
    setCityInput(value);
    if (value.length === 1) {
      loadCities(value[0]);
    } else if (value.length === 0) {
      setCityOptions([]);
      setFilterParams(prev => ({ ...prev, city: null }));
    }
  };

  const handleInputChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFilterParams(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value || null
    }));
  };

  const handleSelectChange = (name, selectedOption) => {
    setFilterParams(prev => ({
      ...prev,
      [name]: selectedOption || null
    }));
  };

  const prepareRequestData = () => {
    return {
      cityId: filterParams.city?.id || null,
      maxRanking: filterParams.maxRanking || null,
      routeId: filterParams.route?.id || null,
      ownsDormitory: filterParams.ownsDormitory || null,
      ownsWtc: filterParams.ownsWtc || null,
      isState: filterParams.isState || null,
      needStarred: filterParams.needStarred || null,
      profileId: user?.profileId,
      ignoreCr: !ignoreCr
    };
  };

  const handleSubmit = async (e) => {
    if (e && e.preventDefault) e.preventDefault();
    setError('');

    try {
      const requestData = prepareRequestData();

      const filteredBody = Object.fromEntries(
        Object.entries(requestData).filter(([_, v]) => v !== null)
      );

      let endpoint;
      let body;
      let isSimpleSequence = false;

      if (sortOption === 'mai') {
        endpoint = `/catalog/sequence/weights/${!ignoreCr}`;
        body = JSON.stringify(filteredBody);
      } else if (sortOption === 'none') {
        endpoint = '/catalog/sequence';
        body = JSON.stringify(filteredBody);
        isSimpleSequence = true;
      } else {
        endpoint = `/catalog/sequence/weight/only/${sortOption}`;
        body = JSON.stringify(filteredBody);
      }

      const response = await authFetch(endpoint, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body
      });

      if (response.status === 422) {
        alert ('bac CR coefficient')
      }

      const data = await response.json();

      if (isSimpleSequence) {
        const newSequence = data.map(id => Number(id));
        setSequence(newSequence);
        setWeights({});
        setCurrentPage(1);
        loadPageData(newSequence.slice(0, pageSize));
        setTotalPages(Math.ceil(newSequence.length / pageSize));
      } else {
        const newSequence = data.map(item => Number(item.key));
        const newWeights = data.reduce((acc, item) => {
          acc[item.key] = item.value;
          return acc;
        }, {});

        setSequence(newSequence);
        setWeights(newWeights);
        setCurrentPage(1);
        loadPageData(newSequence.slice(0, pageSize));
        setTotalPages(Math.ceil(newSequence.length / pageSize));
      }
    } catch (err) {
      alert ('bad Cr coefficient')
    } finally {
    }
  };

  const loadPageData = async (ids) => {
    try {
      if (ids.length === 0) {
        setUniversities([]);
        return;
      }

      const response = await authFetch('/catalog/items', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(ids),
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Ошибка загрузки университетов');
      }

      const data = await response.json();
      setUniversities(data);
    } catch (error) {
      setError(error.message);
    }
  };

  const handlePageChange = (newPage) => {
    const start = (newPage - 1) * pageSize;
    const end = start + pageSize;
    const pageIds = sequence.slice(start, end);
    loadPageData(pageIds);
    setCurrentPage(newPage);
  };

  const handleDelete = async (id) => {
    try {
      const response = await authFetch(`/uni/${id}`, {
        method: 'DELETE',
        headers: {
          'Content-Type': 'application/json'
        }
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Ошибка удаления');
      }

      setUniversities(prev => prev.filter(uni => uni.id !== id));
      setSequence(prev => prev.filter(uniId => uniId !== id));
      setTotalPages(Math.ceil((sequence.length - 1) / pageSize));
      alert('Университет удален');
    } catch (error) {
      setError(error.message);
      alert('Университет НЕ удален');
    }
  };

  return (
    <div className="catalog-container">
      <h1 className="catalog-title">Каталог</h1>

      <div className="filter-toggle-container">
        <button
          onClick={() => setShowFilters(!showFilters)}
          className="filter-toggle-button"
        >
          <h3>. . .</h3>
        </button>
      </div>

      {error && <div className="error-banner">{error}</div>}

      {showFilters && (
        <div className="filter-panel">
          <form onSubmit={handleSubmit}>
            <div className="filter-panel-content">
              <div className="filter-section">
                <h2>Сортировка</h2>
                <div className="sort-options">
                  <div className="form-group">
                    <label>Сортировка:</label>
                    <select
                      value={sortOption}
                      onChange={(e) => setSortOption(e.target.value)}
                    >
                      <option value="none">Без сортировки</option>
                      <option value="mai">МАИ</option>
                      {features.map(feature => (
                        <option key={feature.id} value={feature.id}>
                          {feature.name}
                        </option>
                      ))}
                    </select>
                  </div>

                  <div className="checkbox-group">
                    <label className="checkbox-item">
                      <input
                        type="checkbox"
                        checked={ignoreCr}
                        onChange={(e) => setIgnoreCr(e.target.checked)}
                      />
                      <h3>CR</h3>
                    </label>
                  </div>
                </div>
              </div>

              <div className="filter-divider"></div>

              <div className="filter-section">
                <h2>Фильтрация</h2>
                <div className="form-group">
                  <h3>Город:</h3>
                  <div className="city-select">
                    <input
                      type="text"
                      placeholder="Начните вводить город"
                      value={cityInput}
                      onChange={handleCityInputChange}
                    />
                    {cityOptions.length > 0 && (
                      <select
                        name="city"
                        value={filterParams.city?.id || ''}
                        onChange={(e) => {
                          const selectedCity = cityOptions.find(c => c.id === Number(e.target.value));
                          handleSelectChange('city', selectedCity);
                        }}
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

                <div className="form-group">
                  <h3>Направление:</h3>
                  <select
                    name="route"
                    value={filterParams.route?.id || ''}
                    onChange={(e) => {
                      const selectedRoute = routeOptions.find(r => r.id === Number(e.target.value));
                      handleSelectChange('route', selectedRoute);
                    }}
                  >
                    <option value="">Выберите направление</option>
                    {routeOptions.map(route => (
                      <option key={route.id} value={route.id}>
                        {route.name}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <h3>Максимальный рейтинг:</h3>
                  <input
                    type="number"
                    name="maxRanking"
                    value={filterParams.maxRanking || ''}
                    onChange={handleInputChange}
                  />
                </div>

                <div className="checkbox-group">
                  <label className="checkbox-item">
                    <input
                      type="checkbox"
                      name="ownsDormitory"
                      checked={filterParams.ownsDormitory || false}
                      onChange={handleInputChange}
                    />
                    <h3>Общежитие</h3>
                  </label>

                  <label className="checkbox-item">
                    <input
                      type="checkbox"
                      name="ownsWtc"
                      checked={filterParams.ownsWtc || false}
                      onChange={handleInputChange}
                    />
                    <h3>ВУЦ</h3>
                  </label>

                  <label className="checkbox-item">
                    <input
                      type="checkbox"
                      name="isState"
                      checked={filterParams.isState || false}
                      onChange={handleInputChange}
                    />
                    <h3>Государственный</h3>
                  </label>

                  {user?.role !== 'ADMIN' && (
                    <label className="checkbox-item">
                      <input
                        type="checkbox"
                        name="needStarred"
                        checked={filterParams.needStarred || false}
                        onChange={handleInputChange}
                      />
                      <h3>Только избранные</h3>
                    </label>
                  )}
                </div>
              </div>
            </div>

            <div className="filter-actions">
              <button
                type="submit"
                className="save-button"
              >
                Применить
              </button>
            </div>
          </form>
        </div>
      )}

      {user?.role === 'ADMIN' && (
        <div className="add-university-container">
          <button
            className="add-button"
            onClick={handleAddUniversityClick}
          >
            Добавить университет
          </button>
        </div>
      )}

      <div className="universities-list">
        {universities.map((uni) => (
          <UniversityCard
            key={uni.id}
            university={uni}
            weight={sortOption === 'none' ? undefined : weights[uni.id]}
            isAdmin={user?.role === 'ADMIN'}
            onDelete={() => handleDelete(uni.id)}
            onEdit={() => handleUpdUniversityClick(uni)}
            onView={() => handleViewUniversityClick(uni)}
            authFetch={authFetch}
          />
        ))}
      </div>

      {universities.length === 0 && (
        <div className="no-results">Нет университетов, соответствующих фильтрам</div>
      )}

      {totalPages > 1 && (
        <div className="pagination">
          {Array.from({length: totalPages}, (_, i) => (
            <button
              key={i+1}
              onClick={() => handlePageChange(i+1)}
              disabled={currentPage === i+1}
              className={currentPage === i+1 ? 'active-page' : ''}
            >
              {i+1}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

const UniversityCard = ({ university, weight, isAdmin, onDelete, onEdit, onView, authFetch }) => {
  const [details, setDetails] = useState(null);
  const [loadingDetails, setLoadingDetails] = useState(false);
  const [error, setError] = useState('');

  const loadDetails = async () => {
    try {
      setLoadingDetails(true);
      setError('');
      const response = await authFetch(`/catalog/item/${university.id}`);

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Ошибка загрузки деталей');
      }

      setDetails(await response.json());
    } catch (error) {
      setError(error.message);
    } finally {
      setLoadingDetails(false);
    }
  };

  return (
    <div className="uni-card">
      <UniElement university={university} weight={weight} />

      <div className="uni-actions">
        <button
          className="add-button"
          onClick={onView}
        >
          Подробнее
        </button>

        {isAdmin && (
          <>
            <button className="add-button" onClick={onEdit}>Изменить</button>
            <button className="remove-button-free" onClick={onDelete}>Удалить</button>
          </>
        )}
      </div>

      {error && <div className="error-message">{error}</div>}

      {details && (
        <div className="uni-details">
          <h3><a href={`/university/${details.id}`} className="profile-link">{details.name}</a></h3>
          <div className="details-content">
            <div className="details-section">
              <h4>Основная информация</h4>
              <p>Город: {details.city}</p>
              <p>Рейтинг: {details.ranking}</p>
              <p>Сайт: <a href={details.website} className="profile-link">{details.website}</a></p>
            </div>

            <div className="details-section">
              <h4>Направления подготовки</h4>
              {details.uniRoutes?.map((route, i) => (
                <div key={i} className="route">
                  <h5>Направление #{i+1}</h5>
                  <p>Бюджетных мест: {route.numFreePlaces}</p>
                  <p>Платных мест: {route.numPaidPlaces}</p>

                  <div className="exams-structure">
                    {route.exams?.map((examGroup, j) => (
                      <div key={j} className="exam-group">
                        <h6>Группа экзаменов {j+1}</h6>
                        {examGroup.map((exam, k) => (
                          <div key={k} className="exam-item">
                            {exam.subject} ({exam.score} баллов)
                          </div>
                        ))}
                      </div>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
