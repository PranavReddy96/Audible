import { useMemo } from 'react';
import useAppSelector from './useAppSelector';

const useAuth = () => {
  const { customer, token } = useAppSelector((state) => state.auth);
  return useMemo(() => ({
    isAuthenticated: Boolean(customer && token),
    customer,
    token,
  }), [customer, token]);
};

export default useAuth;

