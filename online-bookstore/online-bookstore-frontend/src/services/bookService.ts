
import api from './api'

export type Book = {
  id: number
  title: string
  author: string
  isbn: string
  price: number
  stockQuantity: number
  category?: {
    id: number
    name: string
  } | null
}

export type Category = {
  id: number
  name: string
}

type PageResponse<T> = {
  content: T[]
}

function extractList<T>(data: T[] | PageResponse<T>): T[] {
  if (Array.isArray(data)) {
    return data
  }

  if (data && Array.isArray((data as PageResponse<T>).content)) {
    return (data as PageResponse<T>).content
  }

  return []
}

export async function getBooks(): Promise<Book[]> {
  const response = await api.get('/books')
  return extractList<Book>(response.data)
}

export async function getCategories(): Promise<Category[]> {
  const response = await api.get('/categories')
  return extractList<Category>(response.data)
}
