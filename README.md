endpoit: localhost:8080/item

### Request Body

#### returns all items
{
    "query": "query { findAll { id title description } }"
}

#### returns item matched by id
{
    "query": "query { findById(id: 1) { id title description } }"
}

#### create new item
{
    "query": "mutation { create(item: { id: 11, title: \"Item 11\", description: \"Description 11\" })}"
}

#### update item using id
{
    "query": "mutation { update(item: { id: 11, title: \"Item Temp 11\", description: \"Description Temp 11\" })}"
}

#### delete item using id
{
    "query": "mutation { delete(id: 1)}"
}