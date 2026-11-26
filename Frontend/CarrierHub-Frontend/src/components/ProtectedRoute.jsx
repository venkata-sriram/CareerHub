import {useContext} from 'react'
import {AuthContext} from '../context/AuthContext'
import {Navigate} from 'react-router-dom'

function ProtectedRoute({children, requiredRole})

{
    const {token, role} = useContext(AuthContext)

    if(!token)
    {
        return <Navigate to="/login" replace/>
    }

    if(requiredRole && role !== requiredRole)
    {
        return <Navigate to="/jobs" replace/>
    }
    return children
}

export default ProtectedRoute